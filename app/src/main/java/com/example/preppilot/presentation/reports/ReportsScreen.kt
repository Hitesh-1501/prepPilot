package com.example.preppilot.presentation.reports

import androidx.compose.runtime.Composable
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute

@Composable
fun ReportsRoute(
    onBackClick: () -> Unit
) {
    DashboardPlaceholderRoute(
        title = "Reports",
        subtitle = "Performance reports, progress charts, and feedback history will be shown here.",
        onBackClick = onBackClick
    )
}
