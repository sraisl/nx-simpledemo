package com.example.nxsimpledemo.backend.api

import com.example.nxsimpledemo.backendlib.model.DemoOverview
import com.example.nxsimpledemo.backendlib.service.DemoOverviewService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/demo")
class DemoOverviewController(
    private val demoOverviewService: DemoOverviewService,
) {
    @GetMapping("/overview")
    fun getOverview(): DemoOverview = demoOverviewService.createOverview()
}
