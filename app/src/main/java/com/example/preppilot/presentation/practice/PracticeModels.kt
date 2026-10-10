package com.example.preppilot.presentation.practice

import androidx.compose.ui.graphics.Color
import androidx.annotation.DrawableRes
import com.example.preppilot.presentation.theme.PrepPilotPalette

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
    val progressColor: Color,
    @DrawableRes val iconRes: Int? = null,
    val isAiRecommendation: Boolean = false,
    val recommendationReason: String = ""
)

data class PracticeModeUi(
    val id: String,
    val title: String,
    val icon: ImageVector? = null,
    val accentColor: Color,
)

enum class PracticePriority(
    val label: String,
    val badgeColor: Color,
    val textColor: Color
) {
    Low(
        label = "Low Priority",
        badgeColor = PrepPilotPalette.LowPriorityContainer,
        textColor = PrepPilotPalette.LowPriorityContent
    ),
    High(
        label = "High Priority",
        badgeColor = PrepPilotPalette.HighPriorityContainer,
        textColor = PrepPilotPalette.HighPriorityContent
    ),
    Medium(
        label = "Medium Priority",
        badgeColor = PrepPilotPalette.MediumPriorityContainer,
        textColor = PrepPilotPalette.MediumPriorityContent
    )
}