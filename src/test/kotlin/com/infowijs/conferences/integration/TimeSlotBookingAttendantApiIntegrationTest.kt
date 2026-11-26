package com.infowijs.conferences.integration

import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

class TimeSlotBookingAttendantApiIntegrationTest : IntegrationTest() {

    // ---- POST /timeslots/bookings/attend ----

    @Test
    fun `POST attendant - 201 the other parent joins their child's booking`() {
        // Booking 2 (Daan): only Sophie attends.
        mockMvc.post("/v1/timeslots/bookings/attend") { asUser(TOM); json("""{"timeSlotBookingId":2}""") }.andExpect {
            status { isCreated() }
            jsonPath("$.parent.firstName") { value("Tom") }
        }
        mockMvc.get("/v1/conferences/1") { asUser(ANNA) }.andExpect {
            jsonPath("$.timeSlots[1].bookings[0].attendants[*].parent.firstName", contains("Sophie", "Tom"))
        }
    }

    @Test
    fun `POST attendant - 400 when the booking is missing`() {
        mockMvc.post("/v1/timeslots/bookings/attend") { asUser(TOM); json("{}") }
            .andExpect { status { isBadRequest() } }
    }

    @Test
    fun `POST attendant - 403 when the parent is not a parent of the child`() {
        mockMvc.post("/v1/timeslots/bookings/attend") { asUser(PETER); json("""{"timeSlotBookingId":2}""") }
            .andExpect { status { isForbidden() } }
    }

    @Test
    fun `POST attendant - 404 for an unknown booking`() {
        mockMvc.post("/v1/timeslots/bookings/attend") { asUser(TOM); json("""{"timeSlotBookingId":999}""") }
            .andExpect { status { isNotFound() } }
    }

    @Test
    fun `POST attendant - 409 when the parent is already attending`() {
        // Booking 1 (Lotte): Sophie already attends.
        mockMvc.post("/v1/timeslots/bookings/attend") { asUser(SOPHIE); json("""{"timeSlotBookingId":1}""") }
            .andExpect { status { isConflict() } }
    }

    // ---- DELETE /timeslots/bookings/attend/{id} ----

    @Test
    fun `DELETE attendant - 204 a parent stops attending`() {
        // Attendant 2: Tom at Lotte's booking.
        mockMvc.delete("/v1/timeslots/bookings/attend/2") { asUser(TOM) }.andExpect { status { isNoContent() } }

        mockMvc.get("/v1/conferences/1") { asUser(ANNA) }.andExpect {
            jsonPath("$.timeSlots[0].bookings[0].attendants[*].parent.firstName", contains("Sophie"))
        }
    }

    @Test
    fun `DELETE attendant - 400 for an id that is not a number`() {
        mockMvc.delete("/v1/timeslots/bookings/attend/abc") { asUser(TOM) }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `DELETE attendant - 403 when a parent removes another parent`() {
        mockMvc.delete("/v1/timeslots/bookings/attend/2") { asUser(SOPHIE) }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `DELETE attendant - 404 for an unknown attendant`() {
        mockMvc.delete("/v1/timeslots/bookings/attend/999") { asUser(TOM) }.andExpect { status { isNotFound() } }
    }
}
