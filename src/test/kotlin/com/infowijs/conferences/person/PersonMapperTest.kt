package com.infowijs.conferences.person

import com.infowijs.conferences.openapi.model.GetPerson
import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.domain.PersonType
import com.infowijs.conferences.person.entity.PersonEntity
import com.infowijs.conferences.person.entity.PersonTypeEntity
import com.infowijs.conferences.person.mapper.toDomain
import com.infowijs.conferences.person.mapper.toGetPerson
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import kotlin.test.assertEquals

class PersonMapperTest {

    @Test
    fun `entity to domain takes the type from the role`() {
        val entity = PersonEntity(id = 7, firstName = "Lotte", lastName = "Bakker", personType = PersonTypeEntity(3, "CHILD"))

        assertEquals(Person(7, "Lotte", "Bakker", PersonType.CHILD), entity.toDomain())
    }

    @Test
    fun `an entity without id cannot become a domain object`() {
        val entity = PersonEntity(firstName = "New", lastName = "Person", personType = PersonTypeEntity(2, "PARENT"))

        assertThrows<IllegalArgumentException> { entity.toDomain() }
    }

    @Test
    fun `domain to API keeps every field`() {
        val api = Person(1, "Anna", "de Vries", PersonType.TEACHER).toGetPerson()

        assertEquals(GetPerson(1, "Anna", "de Vries", GetPerson.PersonType.TEACHER), api)
    }
}
