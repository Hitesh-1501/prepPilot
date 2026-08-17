package com.example.preppilot.presentation.practice

import androidx.compose.ui.graphics.Color


data class PracticeRecommendationUi(
    val title: String,
    val subtitle: String,
    val priority: PracticePriority,
    val progressPercent: Int,
    val logoText: String,
    val logoBackgroundColor: Color,
    val logoContentColor: Color,
    val progressColor: Color
)

data class PracticeModeUi(
    val title: String,
    val iconText: String,
    val accentColor: Color
)

enum class PracticePriority(
    val label: String,
    val badgeColor: Color,
    val textColor: Color
) {
    High(
        label = "High Priority",
        badgeColor = Color(0xFFEDE7FF),
        textColor = Color(0xFF6B4EFF)
    ),
    Medium(
        label = "Medium Priority",
        badgeColor = Color(0xFFFFF0D8),
        textColor = Color(0xFFC56D00)
    )
}
