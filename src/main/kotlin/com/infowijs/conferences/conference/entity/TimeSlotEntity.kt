package com.infowijs.conferences.conference.entity

import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(name = "T_TIME_SLOTS")
class TimeSlotEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conference_id", nullable = false)
    var conference: ConferenceEntity,
    @Column(name = "starts_at", nullable = false)
    var startsAt: LocalDateTime,
    @Column(name = "duration_minutes", nullable = false)
    var durationMinutes: Int,
    @Column(name = "max_conversations", nullable = false)
    var maxConversations: Int = 1,
)
