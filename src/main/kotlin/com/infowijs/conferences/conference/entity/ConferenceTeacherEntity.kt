package com.infowijs.conferences.conference.entity

import jakarta.persistence.*

@Entity
@Table(name = "T_CONFERENCE_TEACHERS")
class ConferenceTeacherEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conference_id", nullable = false)
    var conference: ConferenceEntity
)
