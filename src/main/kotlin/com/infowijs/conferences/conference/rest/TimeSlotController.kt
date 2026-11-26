package com.infowijs.conferences.conference.rest

import com.infowijs.conferences.conference.facade.TimeSlotFacade
import com.infowijs.conferences.openapi.api.TimeSlotApi
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class TimeSlotController(private val timeSlotFacade: TimeSlotFacade) : TimeSlotApi {
    override fun deleteTimeSlot(
        xUserId: Long,
        timeSlotId: Long
    ): ResponseEntity<Unit> {
        timeSlotFacade.delete(xUserId, timeSlotId)
        return ResponseEntity.status(204).build()
    }
}
