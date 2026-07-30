package com.example.preppilot.presentation.dashboard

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
