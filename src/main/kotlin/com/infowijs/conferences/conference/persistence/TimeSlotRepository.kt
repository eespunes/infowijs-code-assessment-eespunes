package com.infowijs.conferences.conference.persistence

import com.infowijs.conferences.conference.entity.TimeSlotEntity
import org.springframework.data.jpa.repository.JpaRepository

interface TimeSlotRepository : JpaRepository<TimeSlotEntity, Long> {
}
