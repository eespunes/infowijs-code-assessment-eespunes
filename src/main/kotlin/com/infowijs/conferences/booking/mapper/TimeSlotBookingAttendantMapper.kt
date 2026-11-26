package com.infowijs.conferences.booking.mapper

import com.infowijs.conferences.booking.domain.TimeSlotBookingAttendant
import com.infowijs.conferences.booking.entity.TimeSlotBookingAttendantEntity
import com.infowijs.conferences.openapi.model.GetTimeSlotBookingAttendant
import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.mapper.toGetPerson

// parent: the person behind parentId, loaded by the facade.
fun TimeSlotBookingAttendantEntity.toDomain(parent: Person) = TimeSlotBookingAttendant(
    id = requireNotNull(id) { "TimeSlotBookingAttendantEntity has no id" },
    timeSlotBookingId = requireNotNull(timeSlotBooking.id) { "Attendant has no booking id" },
    parent = parent,
)

fun TimeSlotBookingAttendant.toGetTimeSlotBookingAttendant() = GetTimeSlotBookingAttendant(
    timeSlotBookingAttendantId = id,
    parent = parent.toGetPerson(),
)
