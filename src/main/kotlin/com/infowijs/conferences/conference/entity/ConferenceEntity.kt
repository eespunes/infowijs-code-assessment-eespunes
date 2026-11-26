package com.infowijs.conferences.conference.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalTime

@Entity
@Table(name = "T_CONFERENCES")
class ConferenceEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "conference_date", nullable = false)
    var date: LocalDate,
    @Column(name = "start_time", nullable = false)
    var startTime: LocalTime,
    @Column(name = "end_time", nullable = false)
    var endTime: LocalTime,
    @OneToMany(mappedBy = "conference", cascade = [CascadeType.ALL], orphanRemoval = true)
    @OrderBy("startsAt")
    var timeSlots: MutableList<TimeSlotEntity> = mutableListOf(),
)
