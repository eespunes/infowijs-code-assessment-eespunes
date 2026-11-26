package com.infowijs.conferences.booking.application

import com.infowijs.conferences.booking.domain.TimeSlotBookingAttendant
import com.infowijs.conferences.booking.facade.TimeSlotBookingAttendantFacade
import com.infowijs.conferences.booking.entity.TimeSlotBookingAttendantEntity
import com.infowijs.conferences.booking.mapper.toDomain
import com.infowijs.conferences.booking.persistence.TimeSlotBookingAttendantRepository
import com.infowijs.conferences.booking.persistence.TimeSlotBookingRepository
import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.facade.PersonFacade
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TimeSlotBookingAttendantFacadeImpl(
    private val timeSlotBookingAttendantRepository: TimeSlotBookingAttendantRepository,
    private val timeSlotBookingRepository: TimeSlotBookingRepository,
    private val personFacade: PersonFacade,
) : TimeSlotBookingAttendantFacade {

    @Transactional
    override fun attend(
        userId: Long,
        timeSlotBookingId: Long
    ): TimeSlotBookingAttendant {
        val timeSlotBooking = timeSlotBookingRepository.findByIdOrNull(timeSlotBookingId)
            ?: throw NotFoundException("Time slot booking $timeSlotBookingId not found")

        if (!personFacade.isParentOf(userId, timeSlotBooking.childId)) {
            throw ForbiddenException("You can only attend to you child's bookings")
        }

        val parent = personFacade.getUser(userId).person
        val attendant = TimeSlotBookingAttendantEntity(timeSlotBooking = timeSlotBooking, parentId = parent.id)
        return timeSlotBookingAttendantRepository.save(attendant).toDomain(parent)
    }

    @Transactional
    override fun unattend(userId: Long, timeSlotBookingAttendantId: Long) {
        val attendant = timeSlotBookingAttendantRepository.findByIdOrNull(timeSlotBookingAttendantId)
            ?: throw NotFoundException("Attendant $timeSlotBookingAttendantId not found")
        if (!personFacade.isTeacher(userId) && attendant.parentId != personFacade.getUser(userId).person.id) {
            throw ForbiddenException("You can only remove yourself as attendant")
        }
        timeSlotBookingAttendantRepository.delete(attendant)
    }
}
