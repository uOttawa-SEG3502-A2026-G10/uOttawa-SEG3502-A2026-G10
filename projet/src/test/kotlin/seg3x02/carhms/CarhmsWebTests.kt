package seg3x02.carhms

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.mock.web.MockHttpSession
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post

@SpringBootTest(properties = ["spring.datasource.url=jdbc:h2:mem:cairn-web;DB_CLOSE_DELAY=-1"])
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class CarhmsWebTests {
    @Autowired
    private lateinit var mvc: MockMvc

    @Test
    fun `anonymous browse excludes private data and state changes need csrf`() {
        mvc.get("/api/hikes").andExpect {
            status { isOk() }
            jsonPath("$.hikes[0].status") { value("OPEN") }
            jsonPath("$.hikes[0].organizerEmail") { doesNotExist() }
            jsonPath("$.hikes[0].emergencyContact") { doesNotExist() }
        }
        mvc.get("/api/me/profile").andExpect { status { isUnauthorized() } }
        mvc.post("/api/login") {
            param("email", "admin@cairn.example")
            param("password", "Cairn-Demo-2026!")
        }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `hiker session cannot access admin features and logout invalidates the session`() {
        val initialToken = requireNotNull(mvc.get("/api/session").andReturn().response.getCookie("XSRF-TOKEN"))
        val login = mvc.post("/api/login") {
            cookie(initialToken)
            header("X-XSRF-TOKEN", initialToken.value)
            param("email", "randonneur@cairn.example")
            param("password", "Cairn-Demo-2026!")
        }.andExpect { status { isNoContent() } }.andReturn()
        val activeSession = login.request.getSession(false) as MockHttpSession
        val nextToken = requireNotNull(mvc.get("/api/session") {
            session = activeSession
        }.andExpect {
            status { isOk() }
            jsonPath("$.email") { value("randonneur@cairn.example") }
        }.andReturn().response.getCookie("XSRF-TOKEN"))
        mvc.get("/api/admin/trail-usage") { session = activeSession }.andExpect { status { isForbidden() } }
        mvc.post("/api/logout") {
            session = activeSession
            cookie(nextToken)
            header("X-XSRF-TOKEN", nextToken.value)
        }.andExpect { status { isNoContent() } }
        assertTrue(activeSession.isInvalid)
    }
}
