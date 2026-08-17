package com.example.preppilot.presentation.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute
import com.example.preppilot.presentation.dashboard.DashboardTab

@Composable
fun PracticeRoute(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onReportsClick: () -> Unit = {},
    onCoachClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onViewAllRecommendationsClick: () -> Unit = {},
    onRecommendationClick: (PracticeRecommendationUi) -> Unit = {},
    onPracticeModeClick: (PracticeModeUi) -> Unit = {}

) {
    PracticeScreen(
        recommendations = PracticeSampleData.recommendations,
        practiceModes = PracticeSampleData.practiceModes,
        onHomeClick = onHomeClick,
        onReportsClick = onReportsClick,
        onCoachClick = onCoachClick,
        onProfileClick = onProfileClick,
        onViewAllRecommendationsClick = onViewAllRecommendationsClick,
        onRecommendationClick = onRecommendationClick,
        onPracticeModeClick = onPracticeModeClick
    )
}


@Composable
private fun PracticeScreen(
    recommendations: List<PracticeRecommendationUi>,
    practiceModes: List<PracticeModeUi>,
    modifier: Modifier = Modifier,
    onHomeClick: () -> Unit,
    onReportsClick: () -> Unit,
    onCoachClick: () -> Unit,
    onProfileClick: () -> Unit,
    onViewAllRecommendationsClick: () -> Unit,
    onRecommendationClick: (PracticeRecommendationUi) -> Unit,
    onPracticeModeClick: (PracticeModeUi) -> Unit
){
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            PracticeBottomBar(
                selectedTab = DashboardTab.Practice,
                onTabClick = { tab ->
                    when (tab) {
                        DashboardTab.Home -> onHomeClick()
                        DashboardTab.Practice -> Unit
                        DashboardTab.Reports -> onReportsClick()
                        DashboardTab.Explore -> onCoachClick()
                        DashboardTab.Profile -> onProfileClick()
                    }
                },
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            PracticeHeader()

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PracticeSectionHeader(
                    title = "Recommended for You",
                    actionText = "View All",
                    onActionClick = onViewAllRecommendationsClick
                )

                recommendations.forEach { recommendation ->
                    PracticeRecommendationCard(
                        recommendation = recommendation,
                        onClick = { onRecommendationClick(recommendation) }
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PracticeSectionHeader(title = "Explore More")

                practiceModes.chunked(4).forEach { rowModes ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowModes.forEach { mode ->
                            PracticeModeCard(
                                mode = mode,
                                modifier = Modifier.weight(1f),
                                onClick = { onPracticeModeClick(mode) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}