package com.infowijs.conferences.person.application

import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.domain.PersonType
import com.infowijs.conferences.person.domain.User
import com.infowijs.conferences.person.facade.PersonFacade
import com.infowijs.conferences.person.persistence.PersonRepository
import com.infowijs.conferences.person.persistence.UserRepository
import com.infowijs.conferences.person.mapper.toDomain
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PersonFacadeImpl(
    private val userRepository: UserRepository,
    private val personRepository: PersonRepository,
) : PersonFacade {

    @Transactional(readOnly = true)
    override fun requireTeacher(userId: Long) {
        if (!isTeacher(userId)) {
            throw ForbiddenException("Only teachers can do this")
        }
    }

    @Transactional(readOnly = true)
    override fun requireUser(userId: Long) {
        if (!userRepository.existsById(userId)) {
            throw ForbiddenException("Unknown user $userId")
        }
    }

    @Transactional(readOnly = true)
    override fun isTeacher(userId: Long): Boolean =
        userRepository.findRoleByUserId(userId) == PersonType.TEACHER.name

    @Transactional(readOnly = true)
    override fun getChildIds(userId: Long): List<Long> =
        userRepository.findChildIdsByUserId(userId)

    @Transactional(readOnly = true)
    override fun isParentOf(userId: Long, childId: Long): Boolean =
        userRepository.countParentChild(userId, childId) > 0

    @Transactional(readOnly = true)
    override fun getAllUsers(): List<User> =
        userRepository.findAll().map { it.toDomain() }

    override fun getUser(userId: Long): User {
        val user = userRepository.findByIdOrNull(userId)?: throw NotFoundException("User $userId not found")
        return user.toDomain()
    }

    @Transactional(readOnly = true)
    override fun getPersons(personIds: Collection<Long>): Map<Long, Person> {
        if (personIds.isEmpty()) return emptyMap()
        return personRepository.findAllById(personIds.toSet()).map { it.toDomain() }.associateBy { it.id }
    }
}
