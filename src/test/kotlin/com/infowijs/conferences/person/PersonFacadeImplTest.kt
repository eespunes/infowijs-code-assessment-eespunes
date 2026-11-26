package com.infowijs.conferences.person

import com.infowijs.conferences.TestData
import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.application.PersonFacadeImpl
import com.infowijs.conferences.person.persistence.PersonRepository
import com.infowijs.conferences.person.persistence.UserRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PersonFacadeImplTest {

    private val userRepository = mockk<UserRepository>()
    private val personRepository = mockk<PersonRepository>()
    private val facade = PersonFacadeImpl(userRepository, personRepository)

    @Test
    fun `a user with the teacher role is a teacher`() {
        every { userRepository.findRoleByUserId(TestData.ANNA) } returns "TEACHER"

        assertTrue(facade.isTeacher(TestData.ANNA))
        assertDoesNotThrow { facade.requireTeacher(TestData.ANNA) }
    }

    @Test
    fun `a parent is not a teacher and requireTeacher refuses them`() {
        every { userRepository.findRoleByUserId(TestData.SOPHIE) } returns "PARENT"

        assertFalse(facade.isTeacher(TestData.SOPHIE))
        assertThrows<ForbiddenException> { facade.requireTeacher(TestData.SOPHIE) }
    }

    @Test
    fun `an unknown user has no role and is not a teacher`() {
        every { userRepository.findRoleByUserId(999) } returns null

        assertFalse(facade.isTeacher(999))
    }

    @Test
    fun `requireUser refuses an unknown user`() {
        every { userRepository.existsById(TestData.SOPHIE) } returns true
        every { userRepository.existsById(999) } returns false

        assertDoesNotThrow { facade.requireUser(TestData.SOPHIE) }
        assertThrows<ForbiddenException> { facade.requireUser(999) }
    }

    @Test
    fun `isParentOf is true only when a parent-child row exists`() {
        every { userRepository.countParentChild(TestData.SOPHIE, 7) } returns 1
        every { userRepository.countParentChild(TestData.SOPHIE, 11) } returns 0

        assertTrue(facade.isParentOf(TestData.SOPHIE, 7))
        assertFalse(facade.isParentOf(TestData.SOPHIE, 11))
    }

    @Test
    fun `getUser of an unknown user throws not found`() {
        every { userRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.getUser(999) }
    }

    @Test
    fun `getPersons with no ids returns an empty map without querying`() {
        assertEquals(emptyMap(), facade.getPersons(emptyList()))
        verify(exactly = 0) { personRepository.findAllById(any()) }
    }
}
