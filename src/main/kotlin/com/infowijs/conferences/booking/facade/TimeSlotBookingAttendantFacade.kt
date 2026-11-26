package com.infowijs.conferences.booking.facade

import com.infowijs.conferences.booking.domain.TimeSlotBookingAttendant

interface TimeSlotBookingAttendantFacade {
    fun attend(userId: Long, timeSlotBookingId: Long): TimeSlotBookingAttendant
    fun unattend(userId: Long, timeSlotBookingAttendantId: Long)
}
