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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PracticeRoute(
    onBackClick: () -> Unit,
    onViewAllRecommendationsClick: () -> Unit = {},
    onRecommendationClick: (PracticeRecommendationUi) -> Unit = {},
    onPracticeModeClick: (PracticeModeUi) -> Unit = {}

) {
    PracticeScreen(
        recommendations = PracticeSampleData.recommendations,
        practiceModes = PracticeSampleData.practiceModes,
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
    onViewAllRecommendationsClick: () -> Unit,
    onRecommendationClick: (PracticeRecommendationUi) -> Unit,
    onPracticeModeClick: (PracticeModeUi) -> Unit
){
    Column(
        modifier = modifier
            .fillMaxSize()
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

        Spacer(modifier = Modifier.height(100.dp)) // Padding for floating bottom bar
    }
}
