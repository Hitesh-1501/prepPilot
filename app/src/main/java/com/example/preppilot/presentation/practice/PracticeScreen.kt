package com.example.preppilot.presentation.practice

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun PracticeRoute(
    onRecommendationClick: (PracticeRecommendationUi) -> Unit = {},
    onPracticeModeClick: (PracticeModeUi) -> Unit = {},
    onExploreInterviewsClick: () -> Unit,
    viewModel: PracticeViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()

    PracticeScreen(
        uiState = uiState,
        onExploreInterviewsClick = onExploreInterviewsClick,
        onRecommendationClick = { recommendation ->
            viewModel.onRecommendationSelected(recommendation)
            onRecommendationClick(recommendation)
        },
        onPracticeModeClick = { mode ->
            viewModel.onPracticeModeSelected(mode)
            onPracticeModeClick(mode)
        },
        onRetryClick = viewModel::retry
    )
}

@Composable
private fun PracticeScreen(
    uiState: PracticeUiState,
    modifier: Modifier = Modifier,
    onExploreInterviewsClick: () -> Unit,
    onRecommendationClick: (PracticeRecommendationUi) -> Unit,
    onPracticeModeClick: (PracticeModeUi) -> Unit,
    onRetryClick: () -> Unit
) {
    when (uiState) {
        PracticeUiState.Loading -> PracticeLoadingContent(modifier = modifier)
        PracticeUiState.Empty -> PracticeEmptyContent(modifier = modifier)
        is PracticeUiState.Error -> PracticeErrorContent(
            message = uiState.message,
            onRetryClick = onRetryClick,
            modifier = modifier
        )
        is PracticeUiState.Content -> PracticeContent(
            recommendations = uiState.recommendations,
            practiceModes = uiState.practiceModes,
            onExploreInterviewsClick = onExploreInterviewsClick,
            onRecommendationClick = onRecommendationClick,
            onPracticeModeClick = onPracticeModeClick,
            modifier = modifier,
            isGeneratingRecommendations = uiState.isGeneratingRecommendations,
        )
    }
}

@Composable
private fun PracticeContent(
    recommendations: List<PracticeRecommendationUi>,
    practiceModes: List<PracticeModeUi>,
    modifier: Modifier = Modifier,
    onExploreInterviewsClick: () -> Unit,
    onRecommendationClick: (PracticeRecommendationUi) -> Unit,
    onPracticeModeClick: (PracticeModeUi) -> Unit,
    isGeneratingRecommendations: Boolean,
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        PracticeHeader()
        var showAllRecommendations by rememberSaveable { mutableStateOf(false) }
        var showAllExploreTopics by rememberSaveable { mutableStateOf(false) }

        val initialRecommendationCount = 5
        val initialRecommendations = recommendations.take(initialRecommendationCount)
        val remainingRecommendations = recommendations.drop(initialRecommendationCount)

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PracticeSectionHeader(
                title = "Recommended for You",
                isLoading = isGeneratingRecommendations,
                actionText = if (remainingRecommendations.isNotEmpty()) {
                    if (showAllRecommendations) "Show less" else "View all"
                } else {
                    null
                },
                onActionClick = {
                    showAllRecommendations = !showAllRecommendations
                }
            )

            initialRecommendations.forEach { recommendation ->
                PracticeRecommendationCard(
                    recommendation = recommendation,
                    onClick = { onRecommendationClick(recommendation) }
                )
            }

            AnimatedVisibility(
                visible = showAllRecommendations && remainingRecommendations.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    remainingRecommendations.forEach { recommendation ->
                        PracticeRecommendationCard(
                            recommendation = recommendation,
                            onClick = { onRecommendationClick(recommendation) }
                        )
                    }
                }
            }
        }

        PracticeInterviewExploreCard(
            onExploreClick = onExploreInterviewsClick
        )

        PracticeExploreMoreSection(
            practiceModes = practiceModes,
            expanded = showAllExploreTopics,
            onExpandedChange = {
                showAllExploreTopics = !showAllExploreTopics
            },
            onPracticeModeClick = onPracticeModeClick
        )
        Spacer(modifier = Modifier.height(50.dp))
    }
}

@Composable
private fun PracticeLoadingContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Loading practice modes...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
private fun PracticeEmptyContent(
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
            text = "No practice modes yet",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Your recommended practice modes will appear here once your preparation data is available.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}



@Composable
private fun PracticeErrorContent(
    message: String,
    onRetryClick: () -> Unit,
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
            text = "Practice unavailable",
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
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Try again",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clickable(onClick = onRetryClick)
                .padding(8.dp)
        )
    }
}