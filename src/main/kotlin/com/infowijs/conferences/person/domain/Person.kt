package com.infowijs.conferences.person.domain

data class Person(
    val id: Long,
    val firstName: String,
    val lastName: String,
    val type: PersonType,
)
