package com.infowijs.conferences.integration

import org.hamcrest.Matchers.hasSize
import org.hamcrest.Matchers.contains
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

class ConferenceApiIntegrationTest : IntegrationTest() {

    private val newConference = """{"date":"2027-01-10","startTime":"18:00","endTime":"19:00","durationMinutes":20,"maxConversations":2}"""

    // ---- GET /conferences ----

    @Test
    fun `GET conferences - 200 a teacher sees every booking`() {
        mockMvc.get("/v1/conferences") { asUser(ANNA) }.andExpect {
            status { isOk() }
            jsonPath("$", hasSize<Any>(2))
            // Evening 2, slot 12: Emma and Noah, so the slot is full.
            jsonPath("$[1].timeSlots[0].bookedConversations") { value(2) }
            jsonPath("$[1].timeSlots[0].available") { value(false) }
            jsonPath("$[1].timeSlots[0].bookings[*].child.firstName", contains("Emma", "Noah"))
        }
    }

    @Test
    fun `GET conferences - 200 a parent sees how full each slot is, but only their own children's bookings`() {
        mockMvc.get("/v1/conferences") { asUser(PETER) }.andExpect {
            status { isOk() }
            jsonPath("$[1].timeSlots[0].bookedConversations") { value(2) }
            jsonPath("$[1].timeSlots[0].bookings[*].child.firstName", contains("Emma"))
            jsonPath("$[1].timeSlots[1].bookedConversations") { value(1) }
            jsonPath("$[1].timeSlots[1].bookings", hasSize<Any>(0))
        }
    }

    @Test
    fun `GET conferences - 403 for an unknown user`() {
        mockMvc.get("/v1/conferences") { asUser(UNKNOWN_USER) }.andExpect {
            status { isForbidden() }
        }
    }

    // ---- POST /conferences ----

    @Test
    fun `POST conferences - 201 a teacher creates a conference with its time slots`() {
        mockMvc.post("/v1/conferences") { asUser(ANNA); json(newConference) }.andExpect {
            status { isCreated() }
            jsonPath("$.date") { value("2027-01-10") }
            jsonPath("$.maxConversations") { value(2) }
            jsonPath("$.timeSlots", hasSize<Any>(3))
            jsonPath("$.timeSlots[0].available") { value(true) }
        }
    }

    @Test
    fun `POST conferences - 400 when a required field is missing`() {
        mockMvc.post("/v1/conferences") { asUser(ANNA); json("""{"date":"2027-01-10","startTime":"18:00","endTime":"19:00"}""") }
            .andExpect { status { isBadRequest() } }
    }

    @Test
    fun `POST conferences - 400 when the duration is not positive`() {
        mockMvc.post("/v1/conferences") {
            asUser(ANNA); json("""{"date":"2027-01-10","startTime":"18:00","endTime":"19:00","durationMinutes":0}""")
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.code") { value(400) }
        }
    }

    @Test
    fun `POST conferences - 400 when the end time is before the start time`() {
        mockMvc.post("/v1/conferences") {
            asUser(ANNA); json("""{"date":"2027-01-10","startTime":"19:00","endTime":"18:00","durationMinutes":10}""")
        }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `POST conferences - 403 for a parent`() {
        mockMvc.post("/v1/conferences") { asUser(SOPHIE); json(newConference) }.andExpect {
            status { isForbidden() }
            jsonPath("$.code") { value(403) }
        }
    }

    // ---- GET /conferences/{id} ----

    @Test
    fun `GET conference - 200 returns the conference with its slots`() {
        mockMvc.get("/v1/conferences/1") { asUser(ANNA) }.andExpect {
            status { isOk() }
            jsonPath("$.conferenceId") { value(1) }
            jsonPath("$.startTime") { value("18:00:00") }
            jsonPath("$.timeSlots", hasSize<Any>(11))
            jsonPath("$.timeSlots[0].bookings[0].child.firstName") { value("Lotte") }
            jsonPath("$.timeSlots[0].bookings[0].attendants[*].parent.firstName", contains("Sophie", "Tom"))
        }
    }

    @Test
    fun `GET conference - 403 for an unknown user`() {
        mockMvc.get("/v1/conferences/1") { asUser(UNKNOWN_USER) }.andExpect {
            status { isForbidden() }
        }
    }

    @Test
    fun `GET conference - 404 for an unknown conference`() {
        mockMvc.get("/v1/conferences/999") { asUser(ANNA) }.andExpect {
            status { isNotFound() }
            jsonPath("$.code") { value(404) }
        }
    }

    // ---- DELETE /conferences/{id} ----

    @Test
    fun `DELETE conference - 204 for a conference without bookings`() {
        mockMvc.post("/v1/conferences") { asUser(ANNA); json(newConference) }.andExpect { status { isCreated() } }

        mockMvc.delete("/v1/conferences/100") { asUser(ANNA) }.andExpect { status { isNoContent() } }
        mockMvc.get("/v1/conferences/100") { asUser(ANNA) }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `DELETE conference - 400 for an id that is not a number`() {
        mockMvc.delete("/v1/conferences/abc") { asUser(ANNA) }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `DELETE conference - 403 for a parent`() {
        mockMvc.delete("/v1/conferences/1") { asUser(SOPHIE) }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `DELETE conference - 404 for an unknown conference`() {
        mockMvc.delete("/v1/conferences/999") { asUser(ANNA) }.andExpect { status { isNotFound() } }
    }

    @Test
    fun `DELETE conference - 409 when the conference has bookings`() {
        mockMvc.delete("/v1/conferences/2") { asUser(ANNA) }.andExpect {
            status { isConflict() }
            jsonPath("$.code") { value(409) }
        }
    }
}
