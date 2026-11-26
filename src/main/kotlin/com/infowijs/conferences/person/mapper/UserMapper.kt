package com.infowijs.conferences.person.mapper

import com.infowijs.conferences.openapi.model.GetUser
import com.infowijs.conferences.person.domain.User
import com.infowijs.conferences.person.entity.UserEntity

fun UserEntity.toDomain() = User(
    id = requireNotNull(id) { "UserEntity has no id" },
    email = email,
    person = person.toDomain(),
)

fun User.toGetUser() = GetUser(
    userId = id,
    email = email,
    person = person.toGetPerson(),
)
