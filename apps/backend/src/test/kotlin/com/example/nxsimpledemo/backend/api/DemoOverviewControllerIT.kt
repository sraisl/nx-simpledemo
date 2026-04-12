package com.example.nxsimpledemo.backend.api

import com.example.nxsimpledemo.backendlib.model.DemoOverview
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.client.TestRestTemplate
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpStatus

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DemoOverviewControllerIT {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var restTemplate: TestRestTemplate

    @Test
    fun `exposes the library payload over HTTP`() {
        val response =
            restTemplate.getForEntity(
                "http://localhost:$port/api/demo/overview",
                DemoOverview::class.java,
            )

        assertThat(response.statusCode).isEqualTo(HttpStatus.OK)
        assertThat(response.body).isNotNull
        assertThat(response.body!!.productName).isEqualTo("Nx Simple Demo")
        assertThat(response.body!!.metrics).hasSize(3)
        assertThat(response.body!!.highlights).extracting<String> { it.accent }
            .containsExactly("library", "autoconfig", "ui")
    }
}
