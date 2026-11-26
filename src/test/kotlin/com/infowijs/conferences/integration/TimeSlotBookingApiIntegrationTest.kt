package com.infowijs.conferences.integration

import org.hamcrest.Matchers.hasSize
import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post

class TimeSlotBookingApiIntegrationTest : IntegrationTest() {

    // ---- POST /timeslots/bookings ----

    @Test
    fun `POST booking - 201 a parent books and is added as attendant`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(SOPHIE); json("""{"timeSlotId":14,"childId":7}""") }.andExpect {
            status { isCreated() }
            jsonPath("$.child.firstName") { value("Lotte") }
            jsonPath("$.attendants[*].parent.firstName", contains("Sophie"))
        }
    }

    @Test
    fun `POST booking - 201 a teacher books for a child and is not added as attendant`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(ANNA); json("""{"timeSlotId":14,"childId":8}""") }.andExpect {
            status { isCreated() }
            jsonPath("$.child.firstName") { value("Daan") }
            jsonPath("$.attendants", hasSize<Any>(0))
        }
    }

    @Test
    fun `POST booking - 400 when the child is missing`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(SOPHIE); json("""{"timeSlotId":14}""") }
            .andExpect { status { isBadRequest() } }
    }

    @Test
    fun `POST booking - 400 when the person is not a child`() {
        // Person 3 is Sophie, a parent.
        mockMvc.post("/v1/timeslots/bookings") { asUser(ANNA); json("""{"timeSlotId":14,"childId":3}""") }.andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value(400) }
        }
    }

    @Test
    fun `POST booking - 403 when a parent books for someone else's child`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(SOPHIE); json("""{"timeSlotId":14,"childId":11}""") }.andExpect {
            status { isForbidden() }
            jsonPath("$.code") { value(403) }
        }
    }

    @Test
    fun `POST booking - 404 for an unknown time slot`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(SOPHIE); json("""{"timeSlotId":999,"childId":7}""") }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `POST booking - 404 for an unknown child`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(ANNA); json("""{"timeSlotId":14,"childId":999}""") }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `POST booking - 409 when the time slot is full`() {
        mockMvc.post("/v1/timeslots/bookings") { asUser(SOPHIE); json("""{"timeSlotId":12,"childId":7}""") }.andExpect {
            status { isConflict() }
            jsonPath("$.code") { value(409) }
        }
    }

    @Test
    fun `POST booking - 409 when the child already has a booking in this conference`() {
        // Noah is already booked at 19:00 on evening 2.
        mockMvc.post("/v1/timeslots/bookings") { asUser(FATIMA); json("""{"timeSlotId":15,"childId":9}""") }.andExpect {
            status { isConflict() }
        }
    }

    // ---- PATCH /timeslots/bookings/{id} ----

    @Test
    fun `PATCH booking - 200 a parent moves their child's booking to a free slot`() {
        // Booking 6: Sem at 19:15, moved to 19:45.
        mockMvc.patch("/v1/timeslots/bookings/6") { asUser(FATIMA); json("""{"timeSlotId":15}""") }.andExpect {
            status { isOk() }
            jsonPath("$.child.firstName") { value("Sem") }
        }
        mockMvc.get("/v1/conferences/2") { asUser(FATIMA) }.andExpect {
            jsonPath("$.timeSlots[1].bookedConversations") { value(0) }
            jsonPath("$.timeSlots[3].bookings[0].child.firstName") { value("Sem") }
        }
    }

    @Test
    fun `PATCH booking - 200 moving a booking to the full slot it is already in changes nothing`() {
        // Booking 4: Emma at 19:00, a slot that is full (2/2).
        mockMvc.patch("/v1/timeslots/bookings/4") { asUser(PETER); json("""{"timeSlotId":12}""") }.andExpect {
            status { isOk() }
            jsonPath("$.child.firstName") { value("Emma") }
        }
    }

    @Test
    fun `PATCH booking - 400 when the time slot is missing`() {
        mockMvc.patch("/v1/timeslots/bookings/6") { asUser(FATIMA); json("{}") }
            .andExpect { status { isBadRequest() } }
    }

    @Test
    fun `PATCH booking - 403 when a parent moves someone else's booking`() {
        mockMvc.patch("/v1/timeslots/bookings/4") { asUser(SOPHIE); json("""{"timeSlotId":15}""") }
            .andExpect { status { isForbidden() } }
    }

    @Test
    fun `PATCH booking - 404 for an unknown booking`() {
        mockMvc.patch("/v1/timeslots/bookings/999") { asUser(ANNA); json("""{"timeSlotId":15}""") }
            .andExpect { status { isNotFound() } }
    }

    @Test
    fun `PATCH booking - 409 when the new time slot is full`() {
        mockMvc.patch("/v1/timeslots/bookings/6") { asUser(FATIMA); json("""{"timeSlotId":12}""") }
            .andExpect { status { isConflict() } }
    }

    @Test
    fun `PATCH booking - 409 when the new time slot belongs to another conference`() {
        mockMvc.patch("/v1/timeslots/bookings/6") { asUser(FATIMA); json("""{"timeSlotId":5}""") }
            .andExpect { status { isConflict() } }
    }

    // ---- DELETE /timeslots/bookings/{id} ----

    @Test
    fun `DELETE booking - 204 a parent cancels their child's booking`() {
        mockMvc.delete("/v1/timeslots/bookings/1") { asUser(TOM) }.andExpect { status { isNoContent() } }

        mockMvc.get("/v1/conferences/1") { asUser(ANNA) }.andExpect {
            jsonPath("$.timeSlots[0].bookedConversations") { value(0) }
        }
    }

    @Test
    fun `DELETE booking - 400 for an id that is not a number`() {
        mockMvc.delete("/v1/timeslots/bookings/abc") { asUser(TOM) }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `DELETE booking - 403 when a parent cancels someone else's booking`() {
        mockMvc.delete("/v1/timeslots/bookings/4") { asUser(SOPHIE) }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `DELETE booking - 404 for an unknown booking`() {
        mockMvc.delete("/v1/timeslots/bookings/999") { asUser(ANNA) }.andExpect { status { isNotFound() } }
    }
}
