package com.infowijs.conferences.booking.facade

import com.infowijs.conferences.booking.domain.TimeSlotBooking

interface TimeSlotBookingFacade {
    fun create(userId: Long, timeSlotId: Long, childId: Long): TimeSlotBooking
    fun delete(userId: Long, timeSlotBookingId: Long)
    fun update(
        userId: Long,
        oldTimeSlotBookingId: Long,
        newTimeSlotId: Long
    ): TimeSlotBooking

    fun getVisibleBookings(userId: Long, conferenceIds: List<Long>): List<TimeSlotBooking>

    /** The bookings with these ids, keyed by booking id. Unknown ids are left out. */
    fun getBookingsById(timeSlotBookingIds: List<Long>): Map<Long, TimeSlotBooking>

    fun countBookingsPerTimeSlot(conferenceIds: List<Long>): Map<Long, Int>
}
