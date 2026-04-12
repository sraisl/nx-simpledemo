package com.example.nxsimpledemo.backendlib.service

import com.example.nxsimpledemo.backendlib.model.DemoHighlight
import com.example.nxsimpledemo.backendlib.model.DemoMetric
import com.example.nxsimpledemo.backendlib.model.DemoOverview

class DemoOverviewService {
    fun createOverview(): DemoOverview =
        DemoOverview(
            productName = "Nx Simple Demo",
            headline = "One workspace for frontend, backend, and shared JVM code.",
            summary =
                "This content originates in backend-lib so the later Spring Boot API can expose a "
                    + "single, well-defined payload that the React frontend renders.",
            status = "READY_FOR_INTEGRATION",
            metrics =
                listOf(
                    DemoMetric(label = "Workspace", value = "Nx 20"),
                    DemoMetric(label = "Frontend", value = "React + TypeScript"),
                    DemoMetric(label = "Backend", value = "Spring Boot + Kotlin"),
                ),
            highlights =
                listOf(
                    DemoHighlight(
                        title = "Shared source of truth",
                        description = "The backend can reuse one domain-oriented service instead of duplicating demo data.",
                        accent = "library",
                    ),
                    DemoHighlight(
                        title = "Boot-friendly integration",
                        description = "Autoconfiguration makes the service available to future Spring Boot applications by dependency alone.",
                        accent = "autoconfig",
                    ),
                    DemoHighlight(
                        title = "Frontend-ready payload",
                        description = "Structured headline, metrics, and highlight sections give the React UI enough material for a richer layout.",
                        accent = "ui",
                    ),
                ),
        )
}
