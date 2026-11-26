package com.infowijs.conferences.person.persistence

import com.infowijs.conferences.person.entity.PersonEntity
import org.springframework.data.jpa.repository.JpaRepository

interface PersonRepository : JpaRepository<PersonEntity, Long>
