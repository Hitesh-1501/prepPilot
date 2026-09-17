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
        onStartPracticingClick = {
            viewModel.getSmartPracticeTopic()?.let(onTopicClick)
        },
        onRetryClick = viewModel::loadTopics
    )
}

@Composable
private fun PracticeCategoryOverviewScreen(
    uiState: PracticeCategoryUiState,
    onBackClick: () -> Unit,
    onDifficultySelected: (PracticeTopicDifficultyFilter) -> Unit,
    onTopicClick: (PracticeTopicUi) -> Unit,
    onStartPracticingClick: () -> Unit,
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
                onTopicClick = onTopicClick,
                onStartPracticingClick = onStartPracticingClick
            )
        }
    }
}


@Composable
private fun CategoryOverviewContent(
    state: PracticeCategoryUiState.Content,
    onBackClick: () -> Unit,
    onDifficultySelected: (PracticeTopicDifficultyFilter) -> Unit,
    onTopicClick: (PracticeTopicUi) -> Unit,
    onStartPracticingClick: () -> Unit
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
            completionPercent = completionPercent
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
                        onClick = { onTopicClick(topic) }
                    )
                }
            }
        }

        val hasStartedPractice = state.topics.any { it.completedQuestionCount > 0 }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onStartPracticingClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (hasStartedPractice) "Continue Practicing" else "Start Practicing",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}


@Composable
private fun CategoryTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        IconButton(
            onClick = {},
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.BookmarkBorder,
                contentDescription = "Save category",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CategoryProgressCard(
    completedQuestions: Int,
    totalQuestions: Int,
    completionPercent: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.10f)
        ),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { completionPercent / 100f },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    strokeWidth = 7.dp,
                    strokeCap = StrokeCap.Round
                )

                Text(
                    text = "$completionPercent%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "Your Progress",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Completed",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "$completedQuestions / $totalQuestions questions",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DifficultyFilters(
    selectedFilter: PracticeTopicDifficultyFilter,
    onDifficultySelected: (PracticeTopicDifficultyFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PracticeTopicDifficultyFilter.entries.forEach { filter ->
            val isSelected = filter == selectedFilter

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onDifficultySelected(filter) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) {
                        Color.Transparent
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                    }
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = filter.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PracticeTopicCard(
    topic: PracticeTopicUi,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.10f)
        )
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = difficultyColor(topic.difficulty).copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${topic.progressPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = difficultyColor(topic.difficulty),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "${topic.questionCount} questions • ${topic.estimatedMinutes} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(7.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = difficultyColor(topic.difficulty).copy(alpha = 0.10f)
                ) {
                    Text(
                        text = topic.difficulty.label,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = difficultyColor(topic.difficulty),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open ${topic.title}",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}


@Composable
private fun EmptyTopicsContent() {
    Text(
        text = "No topics match this difficulty yet.",
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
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

private fun difficultyColor(filter: PracticeTopicDifficultyFilter): Color {
    return when (filter) {
        PracticeTopicDifficultyFilter.All -> Color(0xFF6B4EFF)
        PracticeTopicDifficultyFilter.Beginner -> Color(0xFF27A860)
        PracticeTopicDifficultyFilter.Intermediate -> Color(0xFFFF9B32)
        PracticeTopicDifficultyFilter.Advanced -> Color(0xFFE4565D)
    }
}