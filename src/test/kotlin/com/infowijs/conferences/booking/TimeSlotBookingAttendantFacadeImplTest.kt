package com.infowijs.conferences.booking

import com.infowijs.conferences.TestData
import com.infowijs.conferences.TestData.ANNA
import com.infowijs.conferences.TestData.SOPHIE
import com.infowijs.conferences.TestData.TOM
import com.infowijs.conferences.booking.application.TimeSlotBookingAttendantFacadeImpl
import com.infowijs.conferences.booking.entity.TimeSlotBookingAttendantEntity
import com.infowijs.conferences.booking.entity.TimeSlotBookingEntity
import com.infowijs.conferences.booking.persistence.TimeSlotBookingAttendantRepository
import com.infowijs.conferences.booking.persistence.TimeSlotBookingRepository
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
import java.util.Optional
import kotlin.test.assertEquals

class TimeSlotBookingAttendantFacadeImplTest {

    private val attendantRepository = mockk<TimeSlotBookingAttendantRepository>()
    private val bookingRepository = mockk<TimeSlotBookingRepository>()
    private val personFacade = mockk<PersonFacade>()
    private val facade = TimeSlotBookingAttendantFacadeImpl(attendantRepository, bookingRepository, personFacade)

    private val lotteBooking = TimeSlotBookingEntity(id = 1, timeSlotId = 1, conferenceId = 1, childId = TestData.lotte.id)

    @Test
    fun `attending an unknown booking throws not found`() {
        every { bookingRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.attend(TOM, 999) }
    }

    @Test
    fun `only a parent of the child can attend`() {
        every { bookingRepository.findById(1) } returns Optional.of(lotteBooking)
        every { personFacade.isParentOf(6, TestData.lotte.id) } returns false

        assertThrows<ForbiddenException> { facade.attend(6, 1) }
        verify(exactly = 0) { attendantRepository.save(any()) }
    }

    @Test
    fun `a parent of the child is added as attendant`() {
        every { bookingRepository.findById(1) } returns Optional.of(lotteBooking)
        every { personFacade.isParentOf(TOM, TestData.lotte.id) } returns true
        every { personFacade.getUser(TOM) } returns TestData.tomUser
        every { attendantRepository.save(any<TimeSlotBookingAttendantEntity>()) } answers {
            firstArg<TimeSlotBookingAttendantEntity>().apply { id = 100 }
        }

        val attendant = facade.attend(TOM, 1)

        assertEquals(TestData.attendant(id = 100, bookingId = 1, parent = TestData.tom), attendant)
    }

    @Test
    fun `removing an unknown attendant throws not found`() {
        every { attendantRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.unattend(SOPHIE, 999) }
    }

    @Test
    fun `a parent cannot remove another parent`() {
        val tomAttends = TimeSlotBookingAttendantEntity(id = 2, timeSlotBooking = lotteBooking, parentId = TestData.tom.id)
        every { attendantRepository.findById(2) } returns Optional.of(tomAttends)
        every { personFacade.isTeacher(SOPHIE) } returns false
        every { personFacade.getUser(SOPHIE) } returns TestData.sophieUser

        assertThrows<ForbiddenException> { facade.unattend(SOPHIE, 2) }
        verify(exactly = 0) { attendantRepository.delete(any()) }
    }

    @Test
    fun `a teacher can remove any attendant`() {
        val tomAttends = TimeSlotBookingAttendantEntity(id = 2, timeSlotBooking = lotteBooking, parentId = TestData.tom.id)
        every { attendantRepository.findById(2) } returns Optional.of(tomAttends)
        every { personFacade.isTeacher(ANNA) } returns true
        every { attendantRepository.delete(tomAttends) } just runs

        facade.unattend(ANNA, 2)

        verify { attendantRepository.delete(tomAttends) }
    }
}
