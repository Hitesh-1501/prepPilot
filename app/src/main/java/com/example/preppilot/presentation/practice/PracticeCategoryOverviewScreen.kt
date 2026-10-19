package com.example.preppilot.presentation.practice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

@Composable
fun PracticeCategoryOverviewRoute(
    onBackClick: () -> Unit,
    onTopicClick: (PracticeTopicUi) -> Unit,
    viewModel: PracticeCategoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    PracticeCategoryOverviewScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onDifficultySelected = viewModel::selectDifficulty,
        onTopicClick = onTopicClick,
        onRetryClick = viewModel::loadTopics
    )
}

@Composable
private fun PracticeCategoryOverviewScreen(
    uiState: PracticeCategoryUiState,
    onBackClick: () -> Unit,
    onDifficultySelected: (PracticeTopicDifficultyFilter) -> Unit,
    onTopicClick: (PracticeTopicUi) -> Unit,
    onRetryClick: () -> Unit
) {
    when (uiState) {
        PracticeCategoryUiState.Loading -> {
            CategoryLoadingContent()
        }

        is PracticeCategoryUiState.Error -> {
            CategoryErrorContent(
                message = uiState.message,
                onRetryClick = onRetryClick
            )
        }

        is PracticeCategoryUiState.Content -> {
            CategoryOverviewContent(
                state = uiState,
                onBackClick = onBackClick,
                onDifficultySelected = onDifficultySelected,
                onTopicClick = onTopicClick
            )
        }
    }
}


@Composable
private fun CategoryOverviewContent(
    state: PracticeCategoryUiState.Content,
    onBackClick: () -> Unit,
    onDifficultySelected: (PracticeTopicDifficultyFilter) -> Unit,
    onTopicClick: (PracticeTopicUi) -> Unit
) {
    val filteredTopics = state.topics.filter { topic ->
        state.selectedDifficulty == PracticeTopicDifficultyFilter.All ||
                topic.difficulty == state.selectedDifficulty
    }

    val totalQuestions = state.topics.sumOf { it.questionCount }

    val completedQuestions = state.topics.sumOf {
        it.completedQuestionCount
    }

    val completionPercent = if (totalQuestions == 0) {
        0
    } else {
        (completedQuestions * 100 / totalQuestions)
            .coerceIn(0, 100)
    }

    val accuracyQuestionCount = state.topics.sumOf {
        it.completedQuestionCount
    }

    val accuracyPercent = if (accuracyQuestionCount == 0) {
        0
    } else {
        state.topics.sumOf { topic ->
            topic.accuracyPercent * topic.completedQuestionCount
        } / accuracyQuestionCount
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(
            top = 14.dp,
            bottom = 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        item {
            CategoryTopBar(
                title = state.categoryTitle,
                onBackClick = onBackClick
            )
            if (
                state.recommendationDescription.isNotBlank() ||
                state.recommendationReason.isNotBlank()
            ) {
                Spacer(modifier = Modifier.height(14.dp))

                RecommendationInfoCard(
                    description = state.recommendationDescription,
                    reason = state.recommendationReason
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))

            CategoryProgressCard(
                completedQuestions = completedQuestions,
                totalQuestions = totalQuestions,
                completionPercent = completionPercent,
                accuracyPercent = accuracyPercent
            )
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Choose Difficulty",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))

            DifficultyFilters(
                selectedFilter = state.selectedDifficulty,
                onDifficultySelected = onDifficultySelected
            )
        }

        item {
            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Topics",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (filteredTopics.isEmpty()) {
            item {
                EmptyTopicsContent()
            }
        } else {
            items(
                items = filteredTopics,
                key = { topic -> topic.id }
            ) { topic ->
                PracticeTopicCard(
                    topic = topic,
                    onStartClick = {
                        onTopicClick(topic)
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}


@Composable
private fun CategoryLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun CategoryErrorContent(
    message: String,
    onRetryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Topics unavailable",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        Surface(
            modifier = Modifier.clickable(onClick = onRetryClick),
            color = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Try Again",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}