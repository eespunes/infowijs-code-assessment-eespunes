package com.infowijs.conferences

import com.infowijs.conferences.booking.domain.TimeSlotBookingAttendant
import com.infowijs.conferences.conference.domain.TimeSlot
import com.infowijs.conferences.person.domain.Person
import com.infowijs.conferences.person.domain.PersonType
import com.infowijs.conferences.person.domain.User
import java.time.LocalDateTime

/** Domain objects shared by the unit tests. Ids match src/main/resources/data.sql. */
object TestData {
    val anna = Person(1, "Anna", "de Vries", PersonType.TEACHER)
    val sophie = Person(3, "Sophie", "Bakker", PersonType.PARENT)
    val tom = Person(4, "Tom", "Bakker", PersonType.PARENT)
    val lotte = Person(7, "Lotte", "Bakker", PersonType.CHILD)
    val emma = Person(11, "Emma", "Visser", PersonType.CHILD)

    // User ids equal person ids in the mock data.
    const val ANNA = 1L
    const val SOPHIE = 3L
    const val TOM = 4L

    val sophieUser = User(SOPHIE, "sophie.bakker@mail.example", sophie)
    val tomUser = User(TOM, "tom.bakker@mail.example", tom)

    fun timeSlot(id: Long = 14, conferenceId: Long = 2, maxConversations: Int = 2) = TimeSlot(
        id = id,
        conferenceId = conferenceId,
        startsAt = LocalDateTime.of(2026, 12, 17, 19, 30),
        durationMinutes = 15,
        maxConversations = maxConversations,
    )

    fun attendant(id: Long = 1, bookingId: Long = 100, parent: Person = sophie) =
        TimeSlotBookingAttendant(id = id, timeSlotBookingId = bookingId, parent = parent)
}
