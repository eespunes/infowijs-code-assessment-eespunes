package com.infowijs.conferences.conference.application

import com.infowijs.conferences.conference.domain.Conference
import com.infowijs.conferences.conference.domain.TimeSlot
import com.infowijs.conferences.conference.entity.TimeSlotEntity
import com.infowijs.conferences.conference.facade.TimeSlotFacade
import com.infowijs.conferences.conference.mapper.toDomain
import com.infowijs.conferences.conference.persistence.ConferenceRepository
import com.infowijs.conferences.conference.persistence.TimeSlotRepository
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.facade.PersonFacade
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TimeSlotFacadeImpl(
    private val timeSlotRepository: TimeSlotRepository,
    private val conferenceRepository: ConferenceRepository,
    private val personFacade: PersonFacade,
) : TimeSlotFacade {

    @Transactional
    override fun createAll(conference: Conference, duration: Int, maxConversations: Int?): List<TimeSlot> {
        require(duration > 0) { "duration must be positive." }

        return addTimeSlots(conference, duration, maxConversations ?: 1)
    }

    @Transactional
    override fun delete(userId: Long, timeSlotId: Long) {
        personFacade.requireTeacher(userId)

        val timeSlotEntity = timeSlotRepository.findByIdOrNull(timeSlotId)
            ?: throw NotFoundException("Time slot $timeSlotId not found")

        timeSlotRepository.delete(timeSlotEntity)
        timeSlotRepository.flush()
    }

    override fun getTimeSlot(timeSlotId: Long): TimeSlot {
        val timeSlotEntity = timeSlotRepository.findByIdOrNull(timeSlotId)
            ?: throw NotFoundException("Time slot $timeSlotId not found")

        return timeSlotEntity.toDomain()
    }

    private fun addTimeSlots(conference: Conference, duration: Int, maxConversations: Int): List<TimeSlot> {
        val end = conference.date.atTime(conference.endTime)
        var startsAt = conference.date.atTime(conference.startTime)
        val conferenceEntity = conferenceRepository.getReferenceById(conference.id)

        val timeSlotEntities = mutableListOf<TimeSlotEntity>()

        while (!startsAt.plusMinutes(duration.toLong()).isAfter(end)) {
            timeSlotEntities += TimeSlotEntity(
                conference = conferenceEntity,
                startsAt = startsAt,
                durationMinutes = duration,
                maxConversations = maxConversations,
            )
            startsAt = startsAt.plusMinutes(duration.toLong())
        }

        return timeSlotRepository.saveAll(timeSlotEntities).map { it.toDomain() }
    }
}
