package com.example.preppilot.presentation.dashboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.ui.graphics.Color

object DashboardSampleData {
    val profile = DashboardProfileUi(
        userName = "Hitesh",
        avatarUrl = null
    )
    val progressSummary = DashboardProgressSummaryUi(
        totalInterviews = 0,
        averageScore = 0,
        skillsImproved = 0,
        dayStreak = 0
    )


    val tips = listOf(
        DashboardTipUi(
            title = "Be consistent",
            subtitle = "Practice regularly to see improvement.",
            icon = Icons.AutoMirrored.Rounded.Assignment,
            accentColor = Color(0xFFEF4444)
        ),
        DashboardTipUi(
            title = "Review & learn",
            subtitle = "Analyze feedback and improve your answers.",
            icon = Icons.Rounded.TrackChanges,
            accentColor = Color(0xFF22C55E)
        ),
        DashboardTipUi(
            title = "Stay confident",
            subtitle = "Confidence is key in any interview.",
            icon = Icons.Rounded.Star,
            accentColor = Color(0xFFF59E0B)
        )
    )
    val emptyState = DashboardUiState.Empty(
        profile = profile,
        progressSummary = progressSummary,
        tips = tips,
        selectedTab = DashboardTab.Home
    )
}