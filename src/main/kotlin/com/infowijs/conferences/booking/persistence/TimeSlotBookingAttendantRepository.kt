package com.infowijs.conferences.booking.persistence

import com.infowijs.conferences.booking.entity.TimeSlotBookingAttendantEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TimeSlotBookingAttendantRepository : JpaRepository<TimeSlotBookingAttendantEntity, Long> {
}
