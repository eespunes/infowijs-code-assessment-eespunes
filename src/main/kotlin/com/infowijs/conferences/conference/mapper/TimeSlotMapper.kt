package com.infowijs.conferences.conference.mapper

import com.infowijs.conferences.conference.domain.TimeSlot
import com.infowijs.conferences.conference.entity.TimeSlotEntity
import com.infowijs.conferences.openapi.model.GetTimeSlot
import com.infowijs.conferences.booking.domain.TimeSlotBooking
import com.infowijs.conferences.booking.mapper.toGetTimeSlotBooking
import java.time.ZoneId

fun TimeSlotEntity.toDomain() = TimeSlot(
    id = requireNotNull(id) { "TimeSlotEntity has no id" },
    conferenceId = requireNotNull(conference.id) { "TimeSlotEntity has no conference id" },
    startsAt = startsAt,
    durationMinutes = durationMinutes,
    maxConversations = maxConversations,
)

// bookingsById: the bookings of the response, fetched from the booking module by the caller.
fun TimeSlot.toGetTimeSlot(bookingsById: Map<Long, TimeSlotBooking>) = GetTimeSlot(
    timeSlotId = id,
    // The spec uses date-time (with offset); the database stores local school time.
    startsAt = startsAt.atZone(ZoneId.systemDefault()).toOffsetDateTime(),
    durationMinutes = durationMinutes,
    maxConversations = maxConversations,
    bookedConversations = bookedConversations,
    available = bookedConversations < maxConversations,
    bookings = bookingIds.mapNotNull { bookingsById[it]?.toGetTimeSlotBooking() },
)
