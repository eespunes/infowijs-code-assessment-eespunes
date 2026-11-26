package com.infowijs.conferences.conference.application

import com.infowijs.conferences.booking.facade.TimeSlotBookingFacade
import com.infowijs.conferences.conference.domain.Conference
import com.infowijs.conferences.conference.facade.ConferenceFacade
import com.infowijs.conferences.conference.facade.TimeSlotFacade
import com.infowijs.conferences.conference.entity.ConferenceEntity
import com.infowijs.conferences.conference.mapper.toDomain
import com.infowijs.conferences.conference.persistence.ConferenceRepository
import com.infowijs.conferences.exception.ConflictException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.facade.PersonFacade
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.LocalTime

@Service
class ConferenceFacadeImpl(
    private val conferenceRepository: ConferenceRepository,
    private val timeSlotFacade: TimeSlotFacade,
    private val personFacade: PersonFacade,
    private val timeSlotBookingFacade: TimeSlotBookingFacade
) : ConferenceFacade {
    @Transactional
    override fun create(
        userId: Long,
        date: LocalDate,
        startTime: LocalTime,
        endTime: LocalTime,
        duration: Int,
        maxConversations: Int?
    ): Conference {
        personFacade.requireTeacher(userId)
        require(endTime.isAfter(startTime)) { "endTime must be after startTime" }

        val conference = conferenceRepository
            .save(ConferenceEntity(date = date, startTime = startTime, endTime = endTime))
            .toDomain()
        return conference.copy(timeSlots = timeSlotFacade.createAll(conference, duration, maxConversations))
    }

    @Transactional
    override fun delete(userId: Long, conferenceId: Long) {
        personFacade.requireTeacher(userId)

        val conferenceEntity = conferenceRepository.findByIdOrNull(conferenceId)
            ?: throw NotFoundException("Conference $conferenceId not found")
        requireNoBookings(conferenceId)
        conferenceRepository.delete(conferenceEntity)
    }

    @Transactional(readOnly = true)
    override fun getAll(userId: Long): List<Conference> {
        personFacade.requireUser(userId)
        return withBookings(userId, conferenceRepository.findAll().map { it.toDomain() })
    }

    @Transactional(readOnly = true)
    override fun getById(
        userId: Long,
        conferenceId: Long
    ): Conference {
        personFacade.requireUser(userId)
        val conference = conferenceRepository.findByIdOrNull(conferenceId)
            ?: throw NotFoundException("Conference $conferenceId not found")

        return withBookings(userId, conference.toDomain())
    }

    private fun withBookings(userId: Long, conferences: List<Conference>): List<Conference> {
        val bookingIdsByTimeSlot = timeSlotBookingFacade
            .getVisibleBookings(userId, conferences.map { it.id })
            .groupBy({ it.timeSlotId }, { it.id })

        val bookedPerTimeSlot = timeSlotBookingFacade.countBookingsPerTimeSlot(conferences.map { it.id })
        return conferences.map { conference ->
            conference.copy(timeSlots = conference.timeSlots.map {
                it.copy(
                    bookedConversations = bookedPerTimeSlot[it.id] ?: 0,
                    bookingIds = bookingIdsByTimeSlot[it.id].orEmpty(),
                )
            })
        }
    }

    private fun requireNoBookings(conferenceId: Long) {
        if (timeSlotBookingFacade.countBookingsPerTimeSlot(listOf(conferenceId)).isNotEmpty()) {
            throw ConflictException("Conference $conferenceId already has bookings")
        }
    }

    private fun withBookings(userId: Long, conference: Conference): Conference =
        withBookings(userId, listOf(conference)).single()
}
