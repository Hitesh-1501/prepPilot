package com.example.preppilot.presentation.practice

import androidx.compose.ui.graphics.Color


import androidx.compose.ui.graphics.vector.ImageVector

data class PracticeRecommendationUi(
    val id: String,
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
    val id: String,
    val title: String,
    val icon: ImageVector,
    val accentColor: Color
)

enum class PracticePriority(
    val label: String,
    val badgeColor: Color,
    val textColor: Color
) {

    Low(
        label = "Low Priority",
        badgeColor = Color(0xFFE8F7EE),
        textColor = Color(0xFF248A4A)
    ),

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
