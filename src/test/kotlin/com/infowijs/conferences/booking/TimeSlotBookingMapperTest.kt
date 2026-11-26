package com.infowijs.conferences.booking

import com.infowijs.conferences.TestData
import com.infowijs.conferences.booking.entity.TimeSlotBookingAttendantEntity
import com.infowijs.conferences.booking.entity.TimeSlotBookingEntity
import com.infowijs.conferences.booking.mapper.personIds
import com.infowijs.conferences.booking.mapper.toDomain
import com.infowijs.conferences.booking.mapper.toGetTimeSlotBooking
import com.infowijs.conferences.booking.mapper.toTimeSlotBookingEntity
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class TimeSlotBookingMapperTest {

    private fun lotteBooking(): TimeSlotBookingEntity {
        val booking = TimeSlotBookingEntity(id = 1, timeSlotId = 1, conferenceId = 1, childId = TestData.lotte.id)
        booking.attendants += TimeSlotBookingAttendantEntity(id = 1, timeSlotBooking = booking, parentId = TestData.sophie.id)
        booking.attendants += TimeSlotBookingAttendantEntity(id = 2, timeSlotBooking = booking, parentId = TestData.tom.id)
        return booking
    }

    private val persons = listOf(TestData.lotte, TestData.sophie, TestData.tom).associateBy { it.id }

    @Test
    fun `personIds lists the child and every attending parent`() {
        assertEquals(listOf(7L, 3L, 4L), lotteBooking().personIds())
    }

    @Test
    fun `entity to domain fills in the persons`() {
        val booking = lotteBooking().toDomain(persons)

        assertEquals(TestData.lotte, booking.child)
        assertEquals(listOf(TestData.sophie, TestData.tom), booking.attendants.map { it.parent })
        assertEquals(listOf(1L, 1L), booking.attendants.map { it.timeSlotBookingId })
    }

    @Test
    fun `a missing person is an error, not an empty name`() {
        assertThrows<NoSuchElementException> { lotteBooking().toDomain(mapOf(7L to TestData.lotte)) }
    }

    @Test
    fun `a new booking takes its conference from the time slot`() {
        val entity = TestData.timeSlot(id = 14, conferenceId = 2).toTimeSlotBookingEntity(childId = 7)

        assertEquals(listOf(14L, 2L, 7L), listOf(entity.timeSlotId, entity.conferenceId, entity.childId))
    }

    @Test
    fun `domain to API shows the child and the attending parents`() {
        val api = lotteBooking().toDomain(persons).toGetTimeSlotBooking()

        assertEquals("Lotte", api.child.firstName)
        assertEquals(listOf("Sophie", "Tom"), api.attendants.map { it.parent.firstName })
    }
}
