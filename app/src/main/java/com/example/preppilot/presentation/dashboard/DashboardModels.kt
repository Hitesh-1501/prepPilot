package com.example.preppilot.presentation.dashboard

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class DashboardProfileUi(
    val userName: String = "",
    val avatarUrl: String? = null
)

data class DashboardProgressSummaryUi(
    val totalInterviews: Int = 0,
    val averageScore: Int = 0,
    val skillsImproved: Int = 0,
    val dayStreak: Int = 0
) {
    val hashInterviewHistory: Boolean
        get() = totalInterviews > 0
}

data class DashboardMetricUi(
    val title: String,
    val value: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color,
    val trendText: String? = null
)

data class DashboardRecommendedPracticeUi(
    val title: String,
    val subtitle: String,
    val actionText: String
)

data class DashboardProgressPointUi(
    val label: String,
    val score: Int
)

data class DashboardWeeklySummaryUi(
    val bestScore: String,
    val bestScoreSubtitle: String,
    val interviewsThisWeek: String,
    val interviewsThisWeekSubtitle: String,
    val consistency: String,
    val consistencySubtitle: String
)


data class DashboardSkillScoreUi(
    val skillName: String,
    val score: Int,
    val accentColor: Color
)


data class DashboardWeakTopicUi(
    val title: String,
    val score: Int
)

data class DashboardInterviewReportUi(
    val title: String,
    val date: String,
    val duration: String,
    val score: Int,
    val status: String
)

data class DashboardTipUi(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
)

enum class DashboardTab {
    Home,
    Practice,
    Reports,
    Explore,
    Profile
}
