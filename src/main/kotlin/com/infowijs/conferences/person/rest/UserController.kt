package com.infowijs.conferences.person.rest

import com.infowijs.conferences.openapi.api.UserApi
import com.infowijs.conferences.openapi.model.GetUser
import com.infowijs.conferences.person.facade.PersonFacade
import com.infowijs.conferences.person.mapper.toGetUser
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(private val personFacade: PersonFacade) : UserApi {

    override fun getAllUsers(): ResponseEntity<List<GetUser>> =
        ResponseEntity.ok(personFacade.getAllUsers().map { it.toGetUser() })
}
