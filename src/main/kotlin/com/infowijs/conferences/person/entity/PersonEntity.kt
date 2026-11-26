package com.infowijs.conferences.person.entity

import jakarta.persistence.*

@Entity
@Table(name = "T_PERSONS")
class PersonEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(name = "first_name", nullable = false)
    var firstName: String,
    @Column(name = "last_name", nullable = false)
    var lastName: String,
    @ManyToOne(optional = false)
    @JoinColumn(name = "person_type_id", nullable = false)
    var personType: PersonTypeEntity,
)
