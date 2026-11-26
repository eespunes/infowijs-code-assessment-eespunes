package com.infowijs.conferences.booking.rest

import com.infowijs.conferences.booking.facade.TimeSlotBookingAttendantFacade
import com.infowijs.conferences.booking.mapper.toGetTimeSlotBookingAttendant
import com.infowijs.conferences.openapi.api.TimeSlotBookingAttendantApi
import com.infowijs.conferences.openapi.model.CreateTimeSlotBookingAttendant
import com.infowijs.conferences.openapi.model.GetTimeSlotBookingAttendant
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class TimeSlotBookingAttendantController(
    private val timeSlotBookingAttendantFacade: TimeSlotBookingAttendantFacade,
) : TimeSlotBookingAttendantApi {
    override fun createTimeSlotBookingAttendant(
        xUserId: Long,
        createTimeSlotBookingAttendant: CreateTimeSlotBookingAttendant
    ): ResponseEntity<GetTimeSlotBookingAttendant> {
        val attendant = timeSlotBookingAttendantFacade.attend(xUserId, createTimeSlotBookingAttendant.timeSlotBookingId)
        return ResponseEntity.status(201).body(attendant.toGetTimeSlotBookingAttendant())
    }

    override fun deleteTimeSlotBookingAttendant(
        xUserId: Long,
        timeSlotBookingAttendantId: Long
    ): ResponseEntity<Unit> {
        timeSlotBookingAttendantFacade.unattend(xUserId, timeSlotBookingAttendantId)
        return ResponseEntity.status(204).build()
    }
}
