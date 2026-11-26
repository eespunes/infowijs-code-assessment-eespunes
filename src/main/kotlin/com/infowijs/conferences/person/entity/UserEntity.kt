package com.infowijs.conferences.person.entity

import jakarta.persistence.*

@Entity
@Table(name = "T_USERS")
class UserEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "email", nullable = false, unique = true)
    var email: String,
    @OneToOne(optional = false)
    @JoinColumn(name = "person_id", unique = true)
    var person: PersonEntity
)
