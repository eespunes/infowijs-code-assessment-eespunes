package com.infowijs.conferences.booking

import com.infowijs.conferences.TestData
import com.infowijs.conferences.TestData.ANNA
import com.infowijs.conferences.TestData.SOPHIE
import com.infowijs.conferences.booking.application.TimeSlotBookingFacadeImpl
import com.infowijs.conferences.booking.entity.TimeSlotBookingEntity
import com.infowijs.conferences.booking.facade.TimeSlotBookingAttendantFacade
import com.infowijs.conferences.booking.persistence.TimeSlotBookingRepository
import com.infowijs.conferences.conference.facade.TimeSlotFacade
import com.infowijs.conferences.exception.ConflictException
import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.facade.PersonFacade
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.Optional
import kotlin.test.assertEquals

class TimeSlotBookingFacadeImplTest {

    private val repository = mockk<TimeSlotBookingRepository>()
    private val attendantFacade = mockk<TimeSlotBookingAttendantFacade>()
    private val timeSlotFacade = mockk<TimeSlotFacade>()
    private val personFacade = mockk<PersonFacade>()
    private val facade = TimeSlotBookingFacadeImpl(repository, attendantFacade, timeSlotFacade, personFacade)

    private val lotteId = TestData.lotte.id
    private val emmaId = TestData.emma.id

    @BeforeEach
    fun roles() {
        every { personFacade.isTeacher(ANNA) } returns true
        every { personFacade.isTeacher(SOPHIE) } returns false
        every { personFacade.isParentOf(SOPHIE, lotteId) } returns true
        every { personFacade.isParentOf(SOPHIE, emmaId) } returns false
        every { personFacade.isParentOf(ANNA, any()) } returns false
        every { personFacade.getPersons(any()) } returns
            listOf(TestData.lotte, TestData.emma, TestData.sophie).associateBy { it.id }
    }

    private fun givenFreeSlot(timeSlotId: Long = 14, conferenceId: Long = 2, booked: Long = 0) {
        every { timeSlotFacade.getTimeSlot(timeSlotId) } returns TestData.timeSlot(timeSlotId, conferenceId, maxConversations = 2)
        every { repository.countByTimeSlotId(timeSlotId) } returns booked
        every { repository.existsByChildIdAndConferenceId(any(), conferenceId) } returns false
        every { repository.save(any<TimeSlotBookingEntity>()) } answers { firstArg<TimeSlotBookingEntity>().apply { id = 100 } }
    }

    private fun existingBooking(id: Long = 5, childId: Long = lotteId, timeSlotId: Long = 13, conferenceId: Long = 2) =
        TimeSlotBookingEntity(id = id, timeSlotId = timeSlotId, conferenceId = conferenceId, childId = childId)

    // ---- create ----

    @Test
    fun `a parent cannot book for someone else's child`() {
        assertThrows<ForbiddenException> { facade.create(SOPHIE, 14, emmaId) }
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `a child can have only one booking per conference`() {
        givenFreeSlot()
        every { repository.existsByChildIdAndConferenceId(lotteId, 2) } returns true

        assertThrows<ConflictException> { facade.create(SOPHIE, 14, lotteId) }
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `a full time slot cannot be booked`() {
        givenFreeSlot(booked = 2)

        assertThrows<ConflictException> { facade.create(SOPHIE, 14, lotteId) }
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `a parent who books is added as attendant`() {
        givenFreeSlot()
        val sophieAttends = TestData.attendant(bookingId = 100, parent = TestData.sophie)
        every { attendantFacade.attend(SOPHIE, 100) } returns sophieAttends

        val booking = facade.create(SOPHIE, 14, lotteId)

        assertEquals(100, booking.id)
        assertEquals(2, booking.conferenceId, "the conference is taken from the time slot")
        assertEquals(TestData.lotte, booking.child)
        assertEquals(listOf(sophieAttends), booking.attendants)
    }

    @Test
    fun `a teacher who books is not added as attendant`() {
        givenFreeSlot()

        val booking = facade.create(ANNA, 14, emmaId)

        assertEquals(TestData.emma, booking.child)
        assertEquals(emptyList(), booking.attendants)
        verify(exactly = 0) { attendantFacade.attend(any(), any()) }
    }

    @Test
    fun `a teacher cannot book for a person who is not a child`() {
        // Sophie (a parent) is among the persons getPersons returns.
        assertThrows<IllegalArgumentException> { facade.create(ANNA, 14, TestData.sophie.id) }
        verify(exactly = 0) { repository.save(any()) }
    }

    @Test
    fun `booking for an unknown person throws not found`() {
        // 999 is not among the persons getPersons returns.
        assertThrows<NotFoundException> { facade.create(ANNA, 14, 999) }
        verify(exactly = 0) { repository.save(any()) }
    }

    // ---- update ----

    @Test
    fun `moving an unknown booking throws not found`() {
        every { repository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.update(SOPHIE, 999, 14) }
    }

    @Test
    fun `a parent cannot move someone else's booking`() {
        every { repository.findById(4) } returns Optional.of(existingBooking(id = 4, childId = emmaId))
        givenFreeSlot()

        assertThrows<ForbiddenException> { facade.update(SOPHIE, 4, 14) }
    }

    @Test
    fun `a booking cannot move to a slot of another conference`() {
        every { repository.findById(5) } returns Optional.of(existingBooking(conferenceId = 2))
        givenFreeSlot(timeSlotId = 1, conferenceId = 1)

        assertThrows<ConflictException> { facade.update(SOPHIE, 5, 1) }
    }

    @Test
    fun `a booking cannot move to a full slot`() {
        every { repository.findById(5) } returns Optional.of(existingBooking())
        givenFreeSlot(booked = 2)

        assertThrows<ConflictException> { facade.update(SOPHIE, 5, 14) }
    }

    @Test
    fun `moving a booking to its own full slot changes nothing`() {
        every { repository.findById(5) } returns Optional.of(existingBooking(timeSlotId = 14))
        givenFreeSlot(booked = 2)

        val booking = facade.update(SOPHIE, 5, 14)

        assertEquals(14, booking.timeSlotId)
    }

    @Test
    fun `a booking moves to a free slot of the same conference`() {
        val entity = existingBooking(timeSlotId = 13)
        every { repository.findById(5) } returns Optional.of(entity)
        givenFreeSlot()

        val booking = facade.update(SOPHIE, 5, 14)

        assertEquals(14, booking.timeSlotId)
        assertEquals(14, entity.timeSlotId, "the entity is changed, Hibernate saves it at commit")
    }

    // ---- delete ----

    @Test
    fun `deleting an unknown booking throws not found`() {
        every { repository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.delete(SOPHIE, 999) }
    }

    @Test
    fun `a parent cannot cancel someone else's booking`() {
        every { repository.findById(4) } returns Optional.of(existingBooking(id = 4, childId = emmaId))

        assertThrows<ForbiddenException> { facade.delete(SOPHIE, 4) }
        verify(exactly = 0) { repository.delete(any()) }
    }

    @Test
    fun `a teacher can cancel any booking`() {
        val entity = existingBooking(id = 4, childId = emmaId)
        every { repository.findById(4) } returns Optional.of(entity)
        every { repository.delete(entity) } just runs

        facade.delete(ANNA, 4)

        verify { repository.delete(entity) }
    }

    // ---- reading ----

    @Test
    fun `a teacher sees every booking, a parent only their own children's`() {
        val bookings = listOf(existingBooking(id = 1, childId = lotteId), existingBooking(id = 4, childId = emmaId))
        every { repository.findAllByConferenceIdIn(listOf(2)) } returns bookings
        every { personFacade.getChildIds(SOPHIE) } returns listOf(lotteId, 8)

        assertEquals(listOf(1L, 4L), facade.getVisibleBookings(ANNA, listOf(2)).map { it.id })
        assertEquals(listOf(1L), facade.getVisibleBookings(SOPHIE, listOf(2)).map { it.id })
    }

    @Test
    fun `bookings are counted per time slot`() {
        every { repository.findAllByConferenceIdIn(listOf(2)) } returns listOf(
            existingBooking(id = 4, timeSlotId = 12), existingBooking(id = 5, timeSlotId = 12), existingBooking(id = 6, timeSlotId = 13),
        )

        assertEquals(mapOf(12L to 2, 13L to 1), facade.countBookingsPerTimeSlot(listOf(2)))
    }

    @Test
    fun `getBookingsById loads all persons in one call`() {
        every { repository.findAllById(listOf(1L, 4L)) } returns
            listOf(existingBooking(id = 1, childId = lotteId), existingBooking(id = 4, childId = emmaId))

        val bookings = facade.getBookingsById(listOf(1, 4))

        assertEquals(TestData.lotte, bookings.getValue(1).child)
        assertEquals(TestData.emma, bookings.getValue(4).child)
        verify(exactly = 1) { personFacade.getPersons(any()) }
    }
}
