package com.example.nxsimpledemo.backend.api

import com.example.nxsimpledemo.backendlib.model.DemoHighlight
import com.example.nxsimpledemo.backendlib.model.DemoMetric
import com.example.nxsimpledemo.backendlib.model.DemoOverview
import com.example.nxsimpledemo.backendlib.service.DemoOverviewService
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@WebMvcTest(DemoOverviewController::class)
class DemoOverviewControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockitoBean
    private lateinit var demoOverviewService: DemoOverviewService

    @Test
    fun `returns the overview from backend-lib`() {
        given(demoOverviewService.createOverview()).willReturn(
            DemoOverview(
                productName = "Nx Simple Demo",
                headline = "Shared demo payload",
                summary = "Unit test response",
                status = "TEST",
                metrics = listOf(DemoMetric(label = "Cards", value = "3")),
                highlights =
                    listOf(
                        DemoHighlight(
                            title = "Backend",
                            description = "Uses backend-lib",
                            accent = "api",
                        ),
                    ),
            ),
        )

        mockMvc.get("/api/demo/overview")
            .andExpect {
                status { isOk() }
                content { contentTypeCompatibleWith(MediaType.APPLICATION_JSON) }
                jsonPath("$.productName") { value("Nx Simple Demo") }
                jsonPath("$.headline") { value("Shared demo payload") }
                jsonPath("$.highlights[0].accent") { value("api") }
            }
    }
}
