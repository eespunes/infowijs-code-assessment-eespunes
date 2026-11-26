package com.infowijs.conferences.integration

import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.test.context.jdbc.Sql
import org.springframework.test.web.servlet.MockHttpServletRequestDsl
import org.springframework.test.web.servlet.MockMvc

/**
 * Runs the whole application against H2. Before every test the database is wiped
 * and filled again with schema.sql and data.sql, so each test starts from the mock data.
 *
 * Users (X-User-Id): 1 Anna and 2 Mark are teachers; 3 Sophie and 4 Tom are the parents
 * of Lotte (7) and Daan (8); 5 Fatima of Noah (9) and Sem (10); 6 Peter of Emma (11).
 */
// Own in-memory database: another test context in the same JVM already uses the default one.
@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:integration;DB_CLOSE_DELAY=-1"])
@AutoConfigureMockMvc
@Sql(scripts = ["/reset.sql", "/schema.sql", "/data.sql"])
abstract class IntegrationTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    companion object {
        const val ANNA = 1L
        const val SOPHIE = 3L
        const val TOM = 4L
        const val FATIMA = 5L
        const val PETER = 6L
        const val UNKNOWN_USER = 999L
    }

    fun MockHttpServletRequestDsl.asUser(userId: Long) {
        header("X-User-Id", userId)
    }

    fun MockHttpServletRequestDsl.json(body: String) {
        contentType = MediaType.APPLICATION_JSON
        content = body
    }
}
