package com.example.nxsimpledemo.backendlib.config

import com.example.nxsimpledemo.backendlib.service.DemoOverviewService
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.context.annotation.Bean

@AutoConfiguration
class BackendLibraryAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun demoOverviewService(): DemoOverviewService = DemoOverviewService()
}
