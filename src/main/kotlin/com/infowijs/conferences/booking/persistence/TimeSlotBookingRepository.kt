package com.infowijs.conferences.booking.persistence

import com.infowijs.conferences.booking.entity.TimeSlotBookingEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TimeSlotBookingRepository : JpaRepository<TimeSlotBookingEntity, Long> {
    fun countByTimeSlotId(timeSlotId: Long): Long
    fun existsByChildIdAndConferenceId(childId: Long, conferenceId: Long): Boolean
    fun findAllByConferenceIdIn(conferenceIds: Collection<Long>): List<TimeSlotBookingEntity>
}
