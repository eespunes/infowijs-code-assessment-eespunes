package com.infowijs.conferences.person.entity

import jakarta.persistence.*

@Entity
@Table(name = "T_PERSON_TYPES")
class PersonTypeEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false)
    var role: String
)
