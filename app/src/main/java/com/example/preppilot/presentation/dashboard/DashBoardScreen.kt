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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.preppilot.R


@Composable
fun DashboardRoute() {
    DashboardScreen(
        state = DashboardSampleData.emptyState,
    )
}

@Composable
private fun DashboardScreen(
    state: DashboardUiState.Empty,
    modifier: Modifier = Modifier,
    onStartInterviewClick: () -> Unit = {},
    onExplorePracticeClick: () -> Unit = {},
    onViewAllProgressClick: () -> Unit = {},
    onViewAllTipsClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onTabClick: (DashboardTab) -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            DashboardBottomBar(
                selectedTab = state.selectedTab,
                onTabClick = onTabClick,
                // Removed the large bottom=16.dp padding. bottom=8.dp is usually enough for a clean lift.
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp) // Tighter vertical padding
        ) {
            DashboardHeader(
                userName = state.profile.userName,
                avatarRes = R.drawable.profile_avtar,
                onNotificationClick = onNotificationClick,
                onProfileClick = onProfileClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            DashboardProgressSummaryCard(
                summary = state.progressSummary,
                onViewAllClick = onViewAllProgressClick
            )

            Spacer(modifier = Modifier.height(20.dp)) // Refined spacing

            DashboardEmptyHeroCard(
                illustrationRes = R.drawable.dashboard_illustration,
                onStartInterviewClick = onStartInterviewClick,
                onExplorePracticeClick = onExplorePracticeClick
            )

            Spacer(modifier = Modifier.height(20.dp)) // Refined spacing

            DashboardTipsCard(
                tips = state.tips,
                onViewAllClick = onViewAllTipsClick
            )

            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun DashboardMetricGrid(
    metrics: List<DashboardMetricUi>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        metrics.chunked(2).forEach { rowMetrics ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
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