package com.infowijs.conferences.conference.domain

import java.time.LocalDate
import java.time.LocalTime

data class Conference(
    val id: Long,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val timeSlots: List<TimeSlot>,
) {
    /** Ids of all bookings in this conference that the current user may see. */
    val bookingIds: List<Long> get() = timeSlots.flatMap { it.bookingIds }
}
