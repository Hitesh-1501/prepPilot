package com.example.preppilot.presentation.interview

import androidx.compose.runtime.Composable
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute

@Composable
fun InterviewRoute(
    onBackClick: () -> Unit
) {
    DashboardPlaceholderRoute(
        title = "Start Interview",
        subtitle = "Role selection, interview mode, and AI question flow will come here.",
        onBackClick = onBackClick
    )
}
