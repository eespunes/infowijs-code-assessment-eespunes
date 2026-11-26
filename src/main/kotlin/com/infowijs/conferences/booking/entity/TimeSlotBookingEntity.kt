package com.infowijs.conferences.booking.entity

import jakarta.persistence.*

@Entity
@Table(name = "T_TIME_SLOTS_BOOKINGS")
class TimeSlotBookingEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    // Plain ids: the booking module only talks to the conference module through its facade.
    @Column(name = "time_slot_id", nullable = false)
    var timeSlotId: Long,
    // Stored next to time_slot_id so the database can enforce one booking per child per conference.
    @Column(name = "conference_id", nullable = false)
    var conferenceId: Long,
    // Plain id: the booking module doesn't reference the person module.
    @Column(name = "child_id", nullable = false)
    var childId: Long,
    @OneToMany(mappedBy = "timeSlotBooking", cascade = [CascadeType.ALL], orphanRemoval = true)
    var attendants: MutableList<TimeSlotBookingAttendantEntity> = mutableListOf(),
)
