package com.example.preppilot.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R
import com.example.preppilot.presentation.components.PrepPilotBottomBar

@Composable
fun DashboardRoute(
    onStartInterviewClick: () -> Unit,
    onExplorePracticeClick: () -> Unit,
    onStartPracticeClick: () -> Unit,
    onViewAllProgressClick: () -> Unit,
    onViewAllTipsClick: () -> Unit,
    onViewAllReportsClick: () -> Unit,
    onViewSkillDetailsClick: () -> Unit,
    onViewWeakTopicsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    onTabClick: (DashboardTab) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    DashboardScreen(
        state = state,
        onStartInterviewClick = onStartInterviewClick,
        onExplorePracticeClick = onExplorePracticeClick,
        onStartPracticeClick = onStartPracticeClick,
        onViewAllProgressClick = onViewAllProgressClick,
        onViewAllTipsClick = onViewAllTipsClick,
        onViewAllReportsClick = onViewAllReportsClick,
        onViewSkillDetailsClick = onViewSkillDetailsClick,
        onViewWeakTopicsClick = onViewWeakTopicsClick,
        onNotificationClick = onNotificationClick,
        onProfileClick = onProfileClick,
        onTabClick = { tab ->
            viewModel.onTabSelected(tab)
            onTabClick(tab)
        }
    )
}

@Composable
private fun DashboardScreen(
    state: DashboardUiState,
    modifier: Modifier = Modifier,
    onStartInterviewClick: () -> Unit = {},
    onExplorePracticeClick: () -> Unit = {},
    onStartPracticeClick: () -> Unit = {},
    onViewAllProgressClick: () -> Unit = {},
    onViewAllTipsClick: () -> Unit = {},
    onViewAllReportsClick: () -> Unit = {},
    onViewSkillDetailsClick: () -> Unit = {},
    onViewWeakTopicsClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onTabClick: (DashboardTab) -> Unit = {}
) {
    when (state) {
        DashboardUiState.Loading -> DashboardLoadingContent(modifier = modifier)
        is DashboardUiState.Empty -> DashboardScaffold(
            selectedTab = state.selectedTab,
            onTabClick = onTabClick,
            modifier = modifier
        ) {
            EmptyDashboardContent(
                state = state,
                onStartInterviewClick = onStartInterviewClick,
                onExplorePracticeClick = onExplorePracticeClick,
                onViewAllProgressClick = onViewAllProgressClick,
                onViewAllTipsClick = onViewAllTipsClick,
                onNotificationClick = onNotificationClick,
                onProfileClick = onProfileClick
            )
        }
        is DashboardUiState.Populated -> DashboardScaffold(
            selectedTab = state.selectedTab,
            onTabClick = onTabClick,
            modifier = modifier
        ) {
            PopulatedDashboardContent(
                state = state,
                onStartPracticeClick = onStartPracticeClick,
                onViewAllProgressClick = onViewAllProgressClick,
                onViewAllReportsClick = onViewAllReportsClick,
                onViewSkillDetailsClick = onViewSkillDetailsClick,
                onViewWeakTopicsClick = onViewWeakTopicsClick,
                onNotificationClick = onNotificationClick,
                onProfileClick = onProfileClick
            )
        }
        is DashboardUiState.Error -> DashboardErrorContent(
            message = state.message,
            modifier = modifier
        )
    }
}

@Composable
private fun DashboardScaffold(
    selectedTab: DashboardTab,
    onTabClick: (DashboardTab) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            PrepPilotBottomBar(
                selectedTab = selectedTab,
                onTabClick = onTabClick,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            content()
            Spacer(modifier = Modifier.height(96.dp))
        }
    }
}

@Composable
private fun EmptyDashboardContent(
    state: DashboardUiState.Empty,
    onStartInterviewClick: () -> Unit,
    onExplorePracticeClick: () -> Unit,
    onViewAllProgressClick: () -> Unit,
    onViewAllTipsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    DashboardHeader(
        userName = state.profile.userName,
        avatarRes = R.drawable.profile_avtar,
        onNotificationClick = onNotificationClick,
        onProfileClick = onProfileClick
    )

    DashboardProgressSummaryCard(
        summary = state.progressSummary,
        onViewAllClick = onViewAllProgressClick
    )

    DashboardEmptyHeroCard(
        illustrationRes = R.drawable.dashboard_illustration,
        onStartInterviewClick = onStartInterviewClick,
        onExplorePracticeClick = onExplorePracticeClick
    )

    DashboardTipsCard(
        tips = state.tips,
        onViewAllClick = onViewAllTipsClick
    )
}

@Composable
private fun PopulatedDashboardContent(
    state: DashboardUiState.Populated,
    onStartPracticeClick: () -> Unit,
    onViewAllProgressClick: () -> Unit,
    onViewAllReportsClick: () -> Unit,
    onViewSkillDetailsClick: () -> Unit,
    onViewWeakTopicsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    DashboardHeader(
        userName = state.profile.userName,
        avatarRes = R.drawable.profile_avtar,
        onNotificationClick = onNotificationClick,
        onProfileClick = onProfileClick
    )

    DashboardMetricGrid(metrics = state.metrics)

    state.recommendedPractice?.let { recommendedPractice ->
        DashboardRecommendedPracticeCard(
            recommendedPractice = recommendedPractice,
            onStartPracticeClick = onStartPracticeClick
        )
    }

    DashboardProgressChartCard(
        points = state.progressPoints,
        weeklySummary = state.weeklySummary,
        modifier = Modifier.fillMaxWidth()
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DashboardSkillScoreCard(
            skillScores = state.skillScores,
            onViewDetailsClick = onViewSkillDetailsClick,
            modifier = Modifier.weight(1f)
        )
        DashboardWeakTopicsCard(
            weakTopics = state.weakTopics,
            onViewAllClick = onViewWeakTopicsClick,
            modifier = Modifier.weight(1f)
        )
    }

    DashboardRecentReportsCard(
        reports = state.recentReports,
        onViewAllClick = onViewAllReportsClick
    )
}

@Composable
private fun DashboardMetricGrid(
    metrics: List<DashboardMetricUi>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        metrics.chunked(2).forEach { rowMetrics ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowMetrics.forEach { metric ->
                    DashboardMetricCard(
                        metric = metric,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (rowMetrics.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DashboardLoadingContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Loading dashboard...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DashboardErrorContent(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Dashboard unavailable",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
