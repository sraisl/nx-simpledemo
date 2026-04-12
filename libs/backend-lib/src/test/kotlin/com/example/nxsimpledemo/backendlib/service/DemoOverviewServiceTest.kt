package com.example.nxsimpledemo.backendlib.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class DemoOverviewServiceTest {
    private val service = DemoOverviewService()

    @Test
    fun `creates an overview with frontend-friendly content`() {
        val overview = service.createOverview()

        assertThat(overview.productName).isEqualTo("Nx Simple Demo")
        assertThat(overview.status).isEqualTo("READY_FOR_INTEGRATION")
        assertThat(overview.metrics).hasSize(3)
        assertThat(overview.highlights).extracting<String> { it.accent }
            .containsExactly("library", "autoconfig", "ui")
    }
}
