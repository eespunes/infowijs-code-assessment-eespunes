package com.infowijs.conferences.conference.facade

import com.infowijs.conferences.conference.domain.Conference
import java.time.LocalDate
import java.time.LocalTime

interface ConferenceFacade {
    fun create(
        userId: Long,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        duration: Int,
        maxConversations: Int?
    ): Conference

    fun delete(userId: Long, conferenceId: Long)
    fun getAll(userId: Long): List<Conference>
    fun getById(userId: Long, conferenceId: Long): Conference
}
