package com.infowijs.conferences.conference.mapper

import com.infowijs.conferences.conference.domain.Conference
import com.infowijs.conferences.conference.entity.ConferenceEntity
import com.infowijs.conferences.openapi.model.GetConference
import com.infowijs.conferences.booking.domain.TimeSlotBooking

fun ConferenceEntity.toDomain() = Conference(
    id = requireNotNull(id) { "ConferenceEntity has no id" },
    date = date,
    startTime = startTime,
    endTime = endTime,
    timeSlots = timeSlots.map { it.toDomain() },
)

fun Conference.toGetConference(bookingsById: Map<Long, TimeSlotBooking> = emptyMap()) = GetConference(
    conferenceId = id,
    date = date,
    startTime = startTime,
    endTime = endTime,
    timeSlots = timeSlots.map { it.toGetTimeSlot(bookingsById) },
    maxConversations = timeSlots.firstOrNull()?.maxConversations ?: 1,
)
