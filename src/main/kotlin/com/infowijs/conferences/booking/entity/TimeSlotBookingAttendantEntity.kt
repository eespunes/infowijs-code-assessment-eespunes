package com.infowijs.conferences.booking.entity

import jakarta.persistence.*

@Entity
@Table(name = "T_TIME_SLOTS_BOOKING_ATTENDANTS")
class TimeSlotBookingAttendantEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "time_slot_booking_id", nullable = false)
    var timeSlotBooking: TimeSlotBookingEntity,
    // Plain id: the booking module doesn't reference the person module.
    @Column(name = "parent_id", nullable = false)
    var parentId: Long,
)
