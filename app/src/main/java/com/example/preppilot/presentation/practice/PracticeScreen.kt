package com.example.preppilot.presentation.practice

import androidx.compose.runtime.Composable
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute

@Composable
fun PracticeRoute(
    onBackClick: () -> Unit
) {
    DashboardPlaceholderRoute(
        title = "Practice",
        subtitle = "Practice modes and skill drills will be designed in the next module.",
        onBackClick = onBackClick
    )
}
