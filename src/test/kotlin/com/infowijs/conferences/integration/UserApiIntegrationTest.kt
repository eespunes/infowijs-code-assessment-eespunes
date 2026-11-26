package com.infowijs.conferences.integration

import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get

class UserApiIntegrationTest : IntegrationTest() {

    @Test
    fun `GET users - 200 lists every user with their person`() {
        mockMvc.get("/v1/users").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(6) }
            jsonPath("$[0].email") { value("anna.devries@school.example") }
            jsonPath("$[0].person.personType") { value("TEACHER") }
            jsonPath("$[2].person.firstName") { value("Sophie") }
        }
    }
}
