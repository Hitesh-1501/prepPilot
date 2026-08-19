package com.example.preppilot.presentation.practice
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.ui.graphics.Color

object PracticeSampleData {
    val recommendations = listOf(
        PracticeRecommendationUi(
            title = "Kotlin Interview Questions",
            subtitle = "Kotlin, Coroutines, Collections, OOPs, and more",
            priority = PracticePriority.High,
            progressPercent = 65,
            logoText = "K",
            logoBackgroundColor = Color(0xFFEDE7FF),
            logoContentColor = Color(0xFFFF6A3D),
            progressColor = Color(0xFF6B4EFF)
        ),
        PracticeRecommendationUi(
            title = "Android Development",
            subtitle = "Android Basics, Architecture, Components, API",
            priority = PracticePriority.Medium,
            progressPercent = 40,
            logoText = "A",
            logoBackgroundColor = Color(0xFFE4FAEF),
            logoContentColor = Color(0xFF23A857),
            progressColor = Color(0xFF28C76F)
        ),
        PracticeRecommendationUi(
            title = "Jetpack Compose",
            subtitle = "UI, State, Navigation, Layouts, and more",
            priority = PracticePriority.Medium,
            progressPercent = 35,
            logoText = "C",
            logoBackgroundColor = Color(0xFFEFF5FF),
            logoContentColor = Color(0xFF2B7FFF),
            progressColor = Color(0xFFFFB547)
        )
    )

    val practiceModes = listOf(
        PracticeModeUi(
            title = "DSA Questions",
            icon = Icons.Rounded.Category,
            accentColor = Color(0xFF6B4EFF)
        ),
        PracticeModeUi(
            title = "System Design",
            icon = Icons.Rounded.AccountTree,
            accentColor = Color(0xFF7C3AED)
        ),
        PracticeModeUi(
            title = "Behavioral",
            icon = Icons.Rounded.Forum,
            accentColor = Color(0xFFFF8A3D)
        ),
        PracticeModeUi(
            title = "HR Interview",
            icon = Icons.Rounded.Groups,
            accentColor = Color(0xFFB14CFF)
        )
    )
}
