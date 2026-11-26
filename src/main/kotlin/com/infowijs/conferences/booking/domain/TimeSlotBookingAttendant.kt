package com.infowijs.conferences.booking.domain

import com.infowijs.conferences.person.domain.Person

data class TimeSlotBookingAttendant(
    val id: Long,
    val timeSlotBookingId: Long,
    val parent: Person,
)
