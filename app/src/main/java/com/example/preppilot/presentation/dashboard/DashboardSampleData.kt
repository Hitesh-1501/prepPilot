package com.example.preppilot.presentation.dashboard

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.ui.graphics.Color
import com.example.preppilot.domain.model.dashboard.DashboardInterviewReportUi
import com.example.preppilot.domain.model.dashboard.DashboardMetricUi
import com.example.preppilot.domain.model.dashboard.DashboardProfileUi
import com.example.preppilot.domain.model.dashboard.DashboardProgressPointUi
import com.example.preppilot.domain.model.dashboard.DashboardProgressSummaryUi
import com.example.preppilot.domain.model.dashboard.DashboardRecommendedPracticeUi
import com.example.preppilot.domain.model.dashboard.DashboardSkillScoreUi
import com.example.preppilot.domain.model.dashboard.DashboardTab
import com.example.preppilot.domain.model.dashboard.DashboardTipUi
import com.example.preppilot.domain.model.dashboard.DashboardWeakTopicUi
import com.example.preppilot.domain.model.dashboard.DashboardWeeklySummaryUi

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
    val populatedState = DashboardUiState.Populated(
        profile = profile,
        metrics = listOf(
            DashboardMetricUi(
                title = "Total Interviews",
                value = "24",
                subtitle = "from last week",
                icon = Icons.AutoMirrored.Rounded.Assignment,
                accentColor = Color(0xFF8B5CF6),
                trendText = "+8 from last week"
            ),
            DashboardMetricUi(
                title = "Average Score",
                value = "78%",
                subtitle = "from last week",
                icon = Icons.Rounded.TrackChanges,
                accentColor = Color(0xFF2DD4BF),
                trendText = "+12% from last week"
            ),
            DashboardMetricUi(
                title = "Strongest Skill",
                value = "Problem Solving",
                subtitle = "85%",
                icon = Icons.Rounded.EmojiEvents,
                accentColor = Color(0xFF3B82F6)
            ),
            DashboardMetricUi(
                title = "Weakest Skill",
                value = "System Design",
                subtitle = "52%",
                icon = Icons.Rounded.ErrorOutline,
                accentColor = Color(0xFFFF6B6B)
            )
        ),
        recommendedPractice = DashboardRecommendedPracticeUi(
            title = "System Design Interview",
            subtitle = "Based on your recent performance",
            actionText = "Start Interview"
        ),
        progressPoints = listOf(
            DashboardProgressPointUi("Mon", 22),
            DashboardProgressPointUi("Tue", 34),
            DashboardProgressPointUi("Wed", 20),
            DashboardProgressPointUi("Thu", 58),
            DashboardProgressPointUi("Fri", 50),
            DashboardProgressPointUi("Sat", 76),
            DashboardProgressPointUi("Sun", 68)
        ),
        weeklySummary = DashboardWeeklySummaryUi(
            bestScore = "92%",
            bestScoreSubtitle = "On Sat",
            interviewsThisWeek = "8",
            interviewsThisWeekSubtitle = "+2 from last week",
            consistency = "6 Days",
            consistencySubtitle = "Keep it up!"
        ),
        skillScores = listOf(
            DashboardSkillScoreUi("Problem Solving", 85, Color(0xFF6B4EFF)),
            DashboardSkillScoreUi("Communication", 75, Color(0xFF3B82F6)),
            DashboardSkillScoreUi("Data Structures", 70, Color(0xFF22C55E)),
            DashboardSkillScoreUi("System Design", 52, Color(0xFFFF7A3D)),
            DashboardSkillScoreUi("Behavioral", 68, Color(0xFFFFB547))
        ),
        weakTopics = listOf(
            DashboardWeakTopicUi("Low Level Design", 40),
            DashboardWeakTopicUi("Scalability", 45),
            DashboardWeakTopicUi("Database Design", 48)
        ),
        recentReports = listOf(
            DashboardInterviewReportUi(
                title = "Frontend Developer Interview",
                date = "May 20, 2024",
                duration = "45 mins",
                score = 82,
                status = "Good"
            ),
            DashboardInterviewReportUi(
                title = "System Design Interview",
                date = "May 18, 2024",
                duration = "60 mins",
                score = 65,
                status = "Average"
            ),
            DashboardInterviewReportUi(
                title = "Backend Developer Interview",
                date = "May 15, 2024",
                duration = "50 mins",
                score = 78,
                status = "Good"
            )
        ),
        selectedTab = DashboardTab.Home
    )
}