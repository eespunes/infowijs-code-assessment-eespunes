package com.infowijs.conferences.conference

import com.infowijs.conferences.TestData
import com.infowijs.conferences.booking.domain.TimeSlotBooking
import com.infowijs.conferences.conference.domain.Conference
import com.infowijs.conferences.conference.mapper.toGetConference
import com.infowijs.conferences.conference.mapper.toGetTimeSlot
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ConferenceMapperTest {

    private val emmaBooking =
        TimeSlotBooking(id = 4, timeSlotId = 14, conferenceId = 2, child = TestData.emma, attendants = emptyList())

    @Test
    fun `a slot is available while it has free places`() {
        val slot = TestData.timeSlot(maxConversations = 2).copy(bookedConversations = 1)

        assertTrue(slot.toGetTimeSlot(emptyMap()).available)
        assertFalse(slot.copy(bookedConversations = 2).toGetTimeSlot(emptyMap()).available)
    }

    @Test
    fun `a slot shows only the bookings whose ids it holds`() {
        val slot = TestData.timeSlot().copy(bookedConversations = 2, bookingIds = listOf(4))
        val otherBooking = emmaBooking.copy(id = 5)

        val api = slot.toGetTimeSlot(mapOf(4L to emmaBooking, 5L to otherBooking))

        assertEquals(listOf(4L), api.bookings.map { it.timeSlotBookingId })
        assertEquals(2, api.bookedConversations, "the count still includes bookings the user can't see")
    }

    @Test
    fun `maxConversations of a conference comes from its slots, 1 without slots`() {
        val conference = Conference(2, LocalDate.of(2026, 12, 17), LocalTime.of(19, 0), LocalTime.of(20, 0), listOf(TestData.timeSlot(maxConversations = 2)))

        assertEquals(2, conference.toGetConference().maxConversations)
        assertEquals(1, conference.copy(timeSlots = emptyList()).toGetConference().maxConversations)
    }
}
