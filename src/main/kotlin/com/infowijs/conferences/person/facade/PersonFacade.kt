package com.infowijs.conferences.person.facade

import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.domain.User

interface PersonFacade {
    fun requireTeacher(userId: Long)

    /** Throws ForbiddenException when no user has this id. */
    fun requireUser(userId: Long)

    fun isTeacher(userId: Long): Boolean
    fun getChildIds(userId: Long): List<Long>
    fun isParentOf(userId: Long, childId: Long): Boolean
    fun getUser(userId: Long): User
    fun getAllUsers(): List<User>
    fun getPersons(personIds: Collection<Long>): Map<Long, Person>
}
