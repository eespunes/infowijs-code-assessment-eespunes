package com.infowijs.conferences.booking.domain

import com.infowijs.conferences.person.domain.Person

data class TimeSlotBooking(
    val id: Long,
    val timeSlotId: Long,
    val conferenceId: Long,
    val child: Person,
    val attendants: List<TimeSlotBookingAttendant>,
)
