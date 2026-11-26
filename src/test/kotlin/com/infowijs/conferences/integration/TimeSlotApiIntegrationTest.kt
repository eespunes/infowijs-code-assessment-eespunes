package com.infowijs.conferences.integration

import org.hamcrest.Matchers.hasSize
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get

class TimeSlotApiIntegrationTest : IntegrationTest() {

    @Test
    fun `DELETE time slot - 204 a teacher removes a free slot`() {
        mockMvc.delete("/v1/timeslots/3") { asUser(ANNA) }.andExpect { status { isNoContent() } }

        mockMvc.get("/v1/conferences/1") { asUser(ANNA) }.andExpect {
            jsonPath("$.timeSlots", hasSize<Any>(10))
        }
    }

    @Test
    fun `DELETE time slot - 400 for an id that is not a number`() {
        mockMvc.delete("/v1/timeslots/abc") { asUser(ANNA) }.andExpect { status { isBadRequest() } }
    }

    @Test
    fun `DELETE time slot - 403 for a parent`() {
        mockMvc.delete("/v1/timeslots/3") { asUser(SOPHIE) }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `DELETE time slot - 404 for an unknown slot`() {
        mockMvc.delete("/v1/timeslots/999") { asUser(ANNA) }.andExpect { status { isNotFound() } }
    }
}
