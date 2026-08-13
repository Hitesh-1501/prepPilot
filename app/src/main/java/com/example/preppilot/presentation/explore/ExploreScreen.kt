package com.example.preppilot.presentation.explore

import androidx.compose.runtime.Composable
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute

@Composable
fun ExploreRoute(
    onBackClick: () -> Unit
) {
    DashboardPlaceholderRoute(
        title = "Explore",
        subtitle = "Learning resources, preparation topics, and recommendations will be added here.",
        onBackClick = onBackClick
    )
}
