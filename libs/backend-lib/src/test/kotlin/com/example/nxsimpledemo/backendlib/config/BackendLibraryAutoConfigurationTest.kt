package com.example.nxsimpledemo.backendlib.config

import com.example.nxsimpledemo.backendlib.service.DemoOverviewService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.AutoConfigurations
import org.springframework.boot.test.context.runner.ApplicationContextRunner

class BackendLibraryAutoConfigurationTest {
    private val contextRunner =
        ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(BackendLibraryAutoConfiguration::class.java))

    @Test
    fun `registers demo overview service`() {
        contextRunner.run { context ->
            assertThat(context).hasSingleBean(DemoOverviewService::class.java)
        }
    }
}
