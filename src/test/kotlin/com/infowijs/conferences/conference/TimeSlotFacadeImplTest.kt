package com.infowijs.conferences.conference

import com.infowijs.conferences.conference.application.TimeSlotFacadeImpl
import com.infowijs.conferences.conference.domain.Conference
import com.infowijs.conferences.conference.entity.ConferenceEntity
import com.infowijs.conferences.conference.entity.TimeSlotEntity
import com.infowijs.conferences.conference.persistence.ConferenceRepository
import com.infowijs.conferences.conference.persistence.TimeSlotRepository
import com.infowijs.conferences.exception.ForbiddenException
import com.infowijs.conferences.exception.NotFoundException
import com.infowijs.conferences.person.facade.PersonFacade
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Optional
import kotlin.test.assertEquals

class TimeSlotFacadeImplTest {

    private val timeSlotRepository = mockk<TimeSlotRepository>()
    private val conferenceRepository = mockk<ConferenceRepository>()
    private val personFacade = mockk<PersonFacade>()
    private val facade = TimeSlotFacadeImpl(timeSlotRepository, conferenceRepository, personFacade)

    private val date = LocalDate.of(2027, 1, 10)
    private val conferenceEntity = ConferenceEntity(id = 1, date = date, startTime = LocalTime.of(18, 0), endTime = LocalTime.of(19, 0))

    private fun conference(start: LocalTime = LocalTime.of(18, 0), end: LocalTime = LocalTime.of(19, 0)) =
        Conference(id = 1, date = date, startTime = start, endTime = end, timeSlots = emptyList())

    private fun givenSaveAssignsIds() {
        every { conferenceRepository.getReferenceById(1) } returns conferenceEntity
        every { timeSlotRepository.saveAll(any<Iterable<TimeSlotEntity>>()) } answers {
            firstArg<Iterable<TimeSlotEntity>>().toList().onEachIndexed { i, slot -> slot.id = i + 1L }
        }
    }

    @Test
    fun `createAll splits the evening into slots of the given duration`() {
        givenSaveAssignsIds()

        val slots = facade.createAll(conference(), duration = 20, maxConversations = 2)

        assertEquals(
            listOf(LocalTime.of(18, 0), LocalTime.of(18, 20), LocalTime.of(18, 40)),
            slots.map { it.startsAt.toLocalTime() },
        )
        assertEquals(listOf(2, 2, 2), slots.map { it.maxConversations })
    }

    @Test
    fun `a last slot that would end after the evening is left out`() {
        givenSaveAssignsIds()

        val slots = facade.createAll(conference(), duration = 25, maxConversations = null)

        // 18:00 and 18:25 fit; 18:50 would end at 19:15.
        assertEquals(listOf(LocalDateTime.of(date, LocalTime.of(18, 0)), LocalDateTime.of(date, LocalTime.of(18, 25))), slots.map { it.startsAt })
        assertEquals(listOf(1, 1), slots.map { it.maxConversations }, "maxConversations defaults to 1")
    }

    @Test
    fun `createAll refuses a duration that is not positive`() {
        assertThrows<IllegalArgumentException> { facade.createAll(conference(), duration = 0, maxConversations = 1) }
    }

    @Test
    fun `only a teacher can delete a time slot`() {
        every { personFacade.requireTeacher(3) } throws ForbiddenException("Only teachers can do this")

        assertThrows<ForbiddenException> { facade.delete(3, 5) }
        verify(exactly = 0) { timeSlotRepository.delete(any()) }
    }

    @Test
    fun `deleting an unknown time slot throws not found`() {
        every { personFacade.requireTeacher(1) } just runs
        every { timeSlotRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.delete(1, 999) }
    }

    @Test
    fun `getTimeSlot of an unknown id throws not found`() {
        every { timeSlotRepository.findById(999) } returns Optional.empty()

        assertThrows<NotFoundException> { facade.getTimeSlot(999) }
    }
}
