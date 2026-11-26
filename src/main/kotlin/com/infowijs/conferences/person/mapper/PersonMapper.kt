package com.infowijs.conferences.person.mapper

import com.infowijs.conferences.openapi.model.GetPerson
import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.domain.PersonType
import com.infowijs.conferences.person.entity.PersonEntity

fun PersonEntity.toDomain() = Person(
    id = requireNotNull(id) { "PersonEntity has no id" },
    firstName = firstName,
    lastName = lastName,
    type = PersonType.valueOf(personType.role),
)

fun Person.toGetPerson() = GetPerson(
    personId = id,
    firstName = firstName,
    lastName = lastName,
    personType = GetPerson.PersonType.valueOf(type.name),
)
