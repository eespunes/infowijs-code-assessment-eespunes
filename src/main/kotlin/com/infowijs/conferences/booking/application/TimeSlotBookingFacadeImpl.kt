package com.infowijs.conferences.booking.application

import com.infowijs.conferences.booking.domain.TimeSlotBooking
import com.infowijs.conferences.booking.facade.TimeSlotBookingAttendantFacade
import com.infowijs.conferences.booking.facade.TimeSlotBookingFacade
import com.infowijs.conferences.booking.mapper.personIds
import com.infowijs.conferences.booking.mapper.toDomain
import com.infowijs.conferences.booking.mapper.toTimeSlotBookingEntity
import com.infowijs.conferences.booking.entity.TimeSlotBookingEntity
import com.infowijs.conferences.booking.persistence.TimeSlotBookingRepository
import com.infowijs.conferences.conference.domain.TimeSlot
import com.infowijs.conferences.conference.facade.TimeSlotFacade
import com.infowijs.conferences.exception.ConflictException
import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.domain.PersonType
import com.infowijs.conferences.person.facade.PersonFacade
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TimeSlotBookingFacadeImpl(
    private val timeSlotBookingRepository: TimeSlotBookingRepository,
    private val timeSlotBookingAttendantFacade: TimeSlotBookingAttendantFacade,
    private val timeSlotFacade: TimeSlotFacade,
    private val personFacade: PersonFacade,
) : TimeSlotBookingFacade {
    @Transactional
    override fun create(userId: Long, timeSlotId: Long, childId: Long): TimeSlotBooking {
        requireCanManage(userId, childId)
        // Without this a teacher could book for a parent or a teacher, and an unknown id hit the foreign key (409).
        val child = personFacade.getPersons(listOf(childId))[childId] ?: throw NotFoundException("Person $childId not found")
        require(child.type == PersonType.CHILD) { "Person $childId is not a child" }
        val timeSlot = timeSlotFacade.getTimeSlot(timeSlotId)
        if (timeSlotBookingRepository.existsByChildIdAndConferenceId(childId, timeSlot.conferenceId)) {
            throw ConflictException("Child $childId already has a booking in this conference")
        }
        if (!hasFreePlace(timeSlot)) throw ConflictException("Time slot $timeSlotId is full")

        val booking = toDomain(timeSlotBookingRepository.save(timeSlot.toTimeSlotBookingEntity(childId)))
        // A parent who books comes along; a teacher who books for a child doesn't.
        if (!personFacade.isParentOf(userId, childId)) return booking
        val attendant = timeSlotBookingAttendantFacade.attend(userId, booking.id)
        return booking.copy(attendants = booking.attendants + attendant)
    }

    @Transactional
    override fun delete(userId: Long, timeSlotBookingId: Long) {
        val timeSlotBooking = timeSlotBookingRepository.findByIdOrNull(timeSlotBookingId)
            ?: throw NotFoundException("Time slot booking $timeSlotBookingId not found")
        requireCanManage(userId, timeSlotBooking.childId)
        timeSlotBookingRepository.delete(timeSlotBooking)
    }

    @Transactional
    override fun update(
        userId: Long,
        oldTimeSlotBookingId: Long,
        newTimeSlotId: Long
    ): TimeSlotBooking {
        val timeSlotBooking = timeSlotBookingRepository.findByIdOrNull(oldTimeSlotBookingId)
            ?: throw NotFoundException("Time slot booking $oldTimeSlotBookingId not found")

        val newTimeSlot = timeSlotFacade.getTimeSlot(newTimeSlotId)
        requireCanManage(userId, timeSlotBooking.childId)
        // Already in this slot: nothing to move. Checked before hasFreePlace, which counts this booking too.
        if (newTimeSlot.id == timeSlotBooking.timeSlotId) return toDomain(timeSlotBooking)
        if (newTimeSlot.conferenceId != timeSlotBooking.conferenceId) {
            throw ConflictException("Time slot $newTimeSlotId belongs to another conference")
        }
        if (!hasFreePlace(newTimeSlot)) throw ConflictException("Time slot $newTimeSlotId is full")

        timeSlotBooking.timeSlotId = newTimeSlot.id
        return toDomain(timeSlotBooking)
    }

    @Transactional(readOnly = true)
    override fun getVisibleBookings(userId: Long, conferenceIds: List<Long>): List<TimeSlotBooking> {
        if (conferenceIds.isEmpty()) return emptyList()
        val bookings = timeSlotBookingRepository.findAllByConferenceIdIn(conferenceIds)
        val visible = if (personFacade.isTeacher(userId)) {
            bookings
        } else {
            val childIds = personFacade.getChildIds(userId)
            bookings.filter { it.childId in childIds }
        }
        return toDomain(visible)
    }

    @Transactional(readOnly = true)
    override fun getBookingsById(timeSlotBookingIds: List<Long>): Map<Long, TimeSlotBooking> {
        if (timeSlotBookingIds.isEmpty()) return emptyMap()
        return toDomain(timeSlotBookingRepository.findAllById(timeSlotBookingIds)).associateBy { it.id }
    }

    @Transactional(readOnly = true)
    override fun countBookingsPerTimeSlot(conferenceIds: List<Long>): Map<Long, Int> {
        if (conferenceIds.isEmpty()) return emptyMap()
        return timeSlotBookingRepository.findAllByConferenceIdIn(conferenceIds)
            .groupingBy { it.timeSlotId }
            .eachCount()
    }

    // Loads every child and parent of these bookings in one query, instead of one per booking.
    private fun toDomain(entities: List<TimeSlotBookingEntity>): List<TimeSlotBooking> {
        val persons = personFacade.getPersons(entities.flatMap { it.personIds() })
        return entities.map { it.toDomain(persons) }
    }

    private fun toDomain(entity: TimeSlotBookingEntity): TimeSlotBooking = toDomain(listOf(entity)).single()

    // Teachers can manage every booking, parents only those of their own children.
    private fun requireCanManage(userId: Long, childId: Long) {
        if (!personFacade.isTeacher(userId) && !personFacade.isParentOf(userId, childId)) {
            throw ForbiddenException("You can only manage bookings of your own children")
        }
    }

    private fun hasFreePlace(timeSlot: TimeSlot) =
        timeSlotBookingRepository.countByTimeSlotId(timeSlot.id) < timeSlot.maxConversations
}
