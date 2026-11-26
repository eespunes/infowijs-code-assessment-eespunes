package com.infowijs.conferences.conference

import com.infowijs.conferences.TestData
import com.infowijs.conferences.booking.domain.TimeSlotBooking
import com.infowijs.conferences.booking.facade.TimeSlotBookingFacade
import com.infowijs.conferences.conference.application.ConferenceFacadeImpl
import com.infowijs.conferences.conference.entity.ConferenceEntity
import com.infowijs.conferences.conference.entity.TimeSlotEntity
import com.infowijs.conferences.conference.facade.TimeSlotFacade
import com.infowijs.conferences.conference.persistence.ConferenceRepository
import com.infowijs.conferences.exception.ConflictException
import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.facade.PersonFacade
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Optional
import kotlin.test.assertEquals

class ConferenceFacadeImplTest {

    private val conferenceRepository = mockk<ConferenceRepository>()
    private val timeSlotFacade = mockk<TimeSlotFacade>()
    private val personFacade = mockk<PersonFacade>()
    private val timeSlotBookingFacade = mockk<TimeSlotBookingFacade>()
    private val facade = ConferenceFacadeImpl(conferenceRepository, timeSlotFacade, personFacade, timeSlotBookingFacade)

    private val date = LocalDate.of(2026, 12, 17)

    private fun conferenceEntity(): ConferenceEntity {
        val conference = ConferenceEntity(id = 2, date = date, startTime = LocalTime.of(19, 0), endTime = LocalTime.of(19, 30))
        conference.timeSlots += TimeSlotEntity(12, conference, LocalDateTime.of(date, LocalTime.of(19, 0)), 15, 2)
        conference.timeSlots += TimeSlotEntity(13, conference, LocalDateTime.of(date, LocalTime.of(19, 15)), 15, 2)
        return conference
    }

    private fun booking(id: Long, timeSlotId: Long) =
        TimeSlotBooking(id = id, timeSlotId = timeSlotId, conferenceId = 2, child = TestData.emma, attendants = emptyList())

    @Test
    fun `a parent cannot create a conference`() {
        every { personFacade.requireTeacher(TestData.SOPHIE) } throws ForbiddenException("Only teachers can do this")

        assertThrows<ForbiddenException> {
            facade.create(TestData.SOPHIE, date, LocalTime.of(18, 0), LocalTime.of(19, 0), 10, null)
        }
        verify(exactly = 0) { conferenceRepository.save(any()) }
    }

    @Test
    fun `a conference must end after it starts`() {
        every { personFacade.requireTeacher(TestData.ANNA) } just runs

        assertThrows<IllegalArgumentException> {
            facade.create(TestData.ANNA, date, LocalTime.of(19, 0), LocalTime.of(18, 0), 10, null)
        }
        verify(exactly = 0) { conferenceRepository.save(any()) }
    }

    @Test
    fun `an unknown user cannot read conferences`() {
        every { personFacade.requireUser(999) } throws ForbiddenException("Unknown user 999")

        assertThrows<ForbiddenException> { facade.getAll(999) }
        assertThrows<ForbiddenException> { facade.getById(999, 2) }
    }

    @Test
    fun `a teacher creates a conference with its time slots`() {
        every { personFacade.requireTeacher(TestData.ANNA) } just runs
        every { conferenceRepository.save(any<ConferenceEntity>()) } answers { firstArg<ConferenceEntity>().apply { id = 100 } }
        val slots = listOf(TestData.timeSlot(id = 200, conferenceId = 100))
        every { timeSlotFacade.createAll(match { it.id == 100L }, 15, 2) } returns slots

        val conference = facade.create(TestData.ANNA, date, LocalTime.of(19, 0), LocalTime.of(19, 15), 15, 2)

        assertEquals(100, conference.id)
        assertEquals(slots, conference.timeSlots)
    }

    @Test
    fun `deleting an unknown conference throws not found`() {
        every { personFacade.requireTeacher(TestData.ANNA) } just runs
        every { conferenceRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.delete(TestData.ANNA, 999) }
    }

    @Test
    fun `a conference with bookings cannot be deleted`() {
        every { personFacade.requireTeacher(TestData.ANNA) } just runs
        every { conferenceRepository.findById(2) } returns Optional.of(conferenceEntity())
        every { timeSlotBookingFacade.countBookingsPerTimeSlot(listOf(2)) } returns mapOf(12L to 1)

        assertThrows<ConflictException> { facade.delete(TestData.ANNA, 2) }
        verify(exactly = 0) { conferenceRepository.delete(any()) }
    }

    @Test
    fun `a conference without bookings is deleted`() {
        val entity = conferenceEntity()
        every { personFacade.requireTeacher(TestData.ANNA) } just runs
        every { conferenceRepository.findById(2) } returns Optional.of(entity)
        every { timeSlotBookingFacade.countBookingsPerTimeSlot(listOf(2)) } returns emptyMap()
        every { conferenceRepository.delete(entity) } just runs

        facade.delete(TestData.ANNA, 2)

        verify { conferenceRepository.delete(entity) }
    }

    @Test
    fun `getById of an unknown conference throws not found`() {
        every { personFacade.requireUser(TestData.ANNA) } just runs
        every { conferenceRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.getById(TestData.ANNA, 999) }
    }

    @Test
    fun `each slot counts every booking but only lists the visible ones`() {
        every { personFacade.requireUser(6) } just runs
        every { conferenceRepository.findById(2) } returns Optional.of(conferenceEntity())
        // Slot 12 has two bookings, the user may only see booking 4.
        every { timeSlotBookingFacade.countBookingsPerTimeSlot(listOf(2)) } returns mapOf(12L to 2)
        every { timeSlotBookingFacade.getVisibleBookings(6, listOf(2)) } returns listOf(booking(id = 4, timeSlotId = 12))

        val conference = facade.getById(6, 2)

        val (slot12, slot13) = conference.timeSlots
        assertEquals(2, slot12.bookedConversations)
        assertEquals(listOf(4L), slot12.bookingIds)
        assertEquals(0, slot13.bookedConversations)
        assertEquals(emptyList(), slot13.bookingIds)
        assertEquals(listOf(4L), conference.bookingIds)
    }
}
