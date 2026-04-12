package com.example.nxsimpledemo.backendlib.model

data class DemoOverview(
    val productName: String,
    val headline: String,
    val summary: String,
    val status: String,
    val metrics: List<DemoMetric>,
    val highlights: List<DemoHighlight>,
)
