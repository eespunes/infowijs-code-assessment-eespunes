package com.infowijs.conferences.conference.rest

import com.infowijs.conferences.booking.facade.TimeSlotBookingFacade
import com.infowijs.conferences.conference.facade.ConferenceFacade
import com.infowijs.conferences.conference.mapper.toGetConference
import com.infowijs.conferences.openapi.api.ConferenceApi
import com.infowijs.conferences.openapi.model.CreateConference
import com.infowijs.conferences.openapi.model.GetConference
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class ConferenceController(
    private val conferenceFacade: ConferenceFacade,
    private val timeSlotBookingFacade: TimeSlotBookingFacade,
) : ConferenceApi {
    override fun createConference(
        xUserId: Long,
        createConference: CreateConference
    ): ResponseEntity<GetConference> {
        val conference = conferenceFacade.create(
            xUserId,
            createConference.date,
            createConference.startTime,
            createConference.endTime,
            createConference.durationMinutes,
            createConference.maxConversations
        )
        return ResponseEntity.status(201).body(conference.toGetConference())
    }

    override fun deleteConference(
        xUserId: Long,
        conferenceId: Long
    ): ResponseEntity<Unit> {
        conferenceFacade.delete(xUserId, conferenceId)
        return ResponseEntity.status(204).build()
    }

    override fun getAllConferences(xUserId: Long): ResponseEntity<List<GetConference>> {
        val conferences = conferenceFacade.getAll(xUserId)
        val bookings = timeSlotBookingFacade.getBookingsById(conferences.flatMap { it.bookingIds })
        return ResponseEntity.ok(conferences.map { it.toGetConference(bookings) })
    }

    override fun getConference(
        xUserId: Long,
        conferenceId: Long
    ): ResponseEntity<GetConference> {
        val conference = conferenceFacade.getById(xUserId, conferenceId)
        val bookings = timeSlotBookingFacade.getBookingsById(conference.bookingIds)
        return ResponseEntity.ok(conference.toGetConference(bookings))
    }
}
