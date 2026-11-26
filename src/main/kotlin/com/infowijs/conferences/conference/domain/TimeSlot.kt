package com.infowijs.conferences.conference.domain

import java.time.LocalDateTime

data class TimeSlot(
    val id: Long,
    val conferenceId: Long,
    val startsAt: LocalDateTime,
    val durationMinutes: Int,
    val maxConversations: Int = 1,
    val bookedConversations: Int = 0,
    val bookingIds: List<Long> = emptyList(),
)
