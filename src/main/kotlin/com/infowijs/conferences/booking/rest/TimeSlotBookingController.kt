package com.infowijs.conferences.booking.rest

import com.infowijs.conferences.booking.facade.TimeSlotBookingFacade
import com.infowijs.conferences.booking.mapper.toGetTimeSlotBooking
import com.infowijs.conferences.openapi.api.TimeSlotBookingApi
import com.infowijs.conferences.openapi.model.CreateTimeSlotBooking
import com.infowijs.conferences.openapi.model.GetTimeSlotBooking
import com.infowijs.conferences.openapi.model.UpdateTimeSlotBooking
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class TimeSlotBookingController(
    private val timeSlotBookingFacade: TimeSlotBookingFacade,
) : TimeSlotBookingApi {
    override fun createTimeSlotBooking(
        xUserId: Long,
        createTimeSlotBooking: CreateTimeSlotBooking
    ): ResponseEntity<GetTimeSlotBooking> {
        val timeSlotBooking =
            timeSlotBookingFacade.create(xUserId, createTimeSlotBooking.timeSlotId, createTimeSlotBooking.childId)
        return ResponseEntity.status(201).body(timeSlotBooking.toGetTimeSlotBooking())
    }

    override fun deleteTimeSlotBooking(
        xUserId: Long,
        timeSlotBookingId: Long
    ): ResponseEntity<Unit> {
        timeSlotBookingFacade.delete(xUserId, timeSlotBookingId)
        return ResponseEntity.status(204).build()
    }

    override fun updateTimeSlotBooking(
        xUserId: Long,
        timeSlotBookingId: Long,
        updateTimeSlotBooking: UpdateTimeSlotBooking
    ): ResponseEntity<GetTimeSlotBooking> {
        val timeslotBooking = timeSlotBookingFacade.update(xUserId, timeSlotBookingId, updateTimeSlotBooking.timeSlotId)
        return ResponseEntity.ok(timeslotBooking.toGetTimeSlotBooking())
    }
}
