package com.infowijs.conferences.booking.mapper

import com.infowijs.conferences.booking.domain.TimeSlotBooking
import com.infowijs.conferences.booking.entity.TimeSlotBookingEntity
import com.infowijs.conferences.conference.domain.TimeSlot
import com.infowijs.conferences.openapi.model.GetTimeSlotBooking
import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.mapper.toGetPerson

/** Ids of the persons toDomain needs: the child and every attending parent. */
fun TimeSlotBookingEntity.personIds() = listOf(childId) + attendants.map { it.parentId }

// persons: loaded once by the facade (PersonFacade.getPersons), so mapping runs no queries.
// Must be called inside a transaction: the attendants are loaded lazily.
fun TimeSlotBookingEntity.toDomain(persons: Map<Long, Person>) = TimeSlotBooking(
    id = requireNotNull(id) { "TimeSlotBookingEntity has no id" },
    timeSlotId = timeSlotId,
    conferenceId = conferenceId,
    child = persons.getValue(childId),
    attendants = attendants.map { it.toDomain(persons.getValue(it.parentId)) },
)

// The conference is taken from the time slot, so the two can never point to different conferences.
fun TimeSlot.toTimeSlotBookingEntity(childId: Long) = TimeSlotBookingEntity(
    timeSlotId = id,
    conferenceId = conferenceId,
    childId = childId,
)

fun TimeSlotBooking.toGetTimeSlotBooking() = GetTimeSlotBooking(
    timeSlotBookingId = id,
    child = child.toGetPerson(),
    attendants = attendants.map { it.toGetTimeSlotBookingAttendant() },
)
