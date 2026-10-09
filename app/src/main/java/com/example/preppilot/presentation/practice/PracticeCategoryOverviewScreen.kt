package com.example.preppilot.presentation.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
    val completedQuestions = state.topics.sumOf { it.completedQuestionCount }
    val completionPercent = if (totalQuestions == 0) {
        0
    } else {
        completedQuestions * 100 / totalQuestions
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        CategoryTopBar(
            title = state.categoryTitle,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        CategoryProgressCard(
            completedQuestions = completedQuestions,
            totalQuestions = totalQuestions,
            completionPercent = completionPercent,
            accuracyPercent = 0
        )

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

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Topics",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredTopics.isEmpty()) {
            EmptyTopicsContent()
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filteredTopics.forEach { topic ->
                    PracticeTopicCard(
                        topic = topic,
                        onStartClick = { onTopicClick(topic) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))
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