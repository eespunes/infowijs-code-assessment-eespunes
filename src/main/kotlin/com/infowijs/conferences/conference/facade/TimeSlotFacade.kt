package com.infowijs.conferences.conference.facade

import com.infowijs.conferences.conference.domain.Conference
import com.infowijs.conferences.conference.domain.TimeSlot

interface TimeSlotFacade {
    fun createAll(conference: Conference, duration: Int, maxConversations: Int?): List<TimeSlot>
    fun delete(userId: Long, timeSlotId: Long)
    fun getTimeSlot(timeSlotId: Long): TimeSlot
}
