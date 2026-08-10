package com.example.preppilot.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

            // Bottom spacer to ensure scrolling past the bottom bar
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}