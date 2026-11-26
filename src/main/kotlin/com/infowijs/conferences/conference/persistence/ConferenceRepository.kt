package com.infowijs.conferences.conference.persistence

import com.infowijs.conferences.conference.entity.ConferenceEntity
import org.springframework.data.jpa.repository.JpaRepository

interface ConferenceRepository : JpaRepository<ConferenceEntity, Long>
