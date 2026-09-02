package com.example.preppilot.presentation.dashboard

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

sealed interface DashboardUiState {
    data object Loading : DashboardUiState

    data class Empty(
        val profile: DashboardProfileUi = DashboardProfileUi(),
        val progressSummary: DashboardProgressSummaryUi = DashboardProgressSummaryUi(),
        val tips: List<DashboardTipUi> = emptyList(),
        val selectedTab: DashboardTab = DashboardTab.Home
    ) : DashboardUiState

    data class Populated(
        val profile: DashboardProfileUi = DashboardProfileUi(),
        val metrics: List<DashboardMetricUi> = emptyList(),
        val recommendedPractice: DashboardRecommendedPracticeUi? = null,
        val progressPoints: List<DashboardProgressPointUi> = emptyList(),
        val weeklySummary: DashboardWeeklySummaryUi? = null,
        val skillScores: List<DashboardSkillScoreUi> = emptyList(),
        val weakTopics: List<DashboardWeakTopicUi> = emptyList(),
        val recentReports: List<DashboardInterviewReportUi> = emptyList(),
        val selectedTab: DashboardTab = DashboardTab.Home
    ) : DashboardUiState

    data class Error(
        val message: String
    ) : DashboardUiState
}
