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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel


@Composable
fun TopicQuestionsListRoute(
    onBackClick: () -> Unit,
    onQuestionClick: (PracticeQuestionUi) -> Unit,
    viewModel: TopicQuestionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    TopicQuestionsListScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onFilterSelected = viewModel::selectFilter,
        onQuestionClick = onQuestionClick,
        onRetryClick = viewModel::loadQuestions
    )
}

@Composable
private fun TopicQuestionsListScreen(
    uiState: TopicQuestionsUiState,
    onBackClick: () -> Unit,
    onFilterSelected: (QuestionListFilter) -> Unit,
    onQuestionClick: (PracticeQuestionUi) -> Unit,
    onRetryClick: () -> Unit
) {
    when (uiState) {
        TopicQuestionsUiState.Loading -> TopicQuestionsLoadingContent()

        is TopicQuestionsUiState.Error -> TopicQuestionsErrorContent(
            message = uiState.message,
            onRetryClick = onRetryClick
        )

        is TopicQuestionsUiState.Content -> TopicQuestionsContent(
            state = uiState,
            onBackClick = onBackClick,
            onFilterSelected = onFilterSelected,
            onQuestionClick = onQuestionClick
        )
    }
}

@Composable
private fun TopicQuestionsContent(
    state: TopicQuestionsUiState.Content,
    onBackClick: () -> Unit,
    onFilterSelected: (QuestionListFilter) -> Unit,
    onQuestionClick: (PracticeQuestionUi) -> Unit
) {
    val visibleQuestions = state.questions.filter { question ->
        when (state.selectedFilter) {
            QuestionListFilter.All -> true
            QuestionListFilter.Unattempted ->
                question.status == QuestionAttemptStatus.Unattempted

            QuestionListFilter.Attempted ->
                question.status != QuestionAttemptStatus.Unattempted
        }
    }

    val attemptedCount = state.questions.count {
        it.status != QuestionAttemptStatus.Unattempted
    }

    val continueQuestion = visibleQuestions.firstOrNull {
        it.status == QuestionAttemptStatus.Unattempted
    } ?: visibleQuestions.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        TopicQuestionsTopBar(
            title = state.topicTitle,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${state.questions.size} Questions",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        QuestionFilters(
            selectedFilter = state.selectedFilter,
            allCount = state.questions.size,
            unattemptedCount = state.questions.size - attemptedCount,
            attemptedCount = attemptedCount,
            onFilterSelected = onFilterSelected
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (visibleQuestions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No questions in this section yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = visibleQuestions,
                    key = { it.id }
                ) { question ->
                    PracticeQuestionCard(
                        question = question,
                        onClick = { onQuestionClick(question) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        Button(
            onClick = { continueQuestion?.let(onQuestionClick) },
            enabled = continueQuestion != null,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (attemptedCount == 0) "Start Practice" else "Continue",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun TopicQuestionsTopBar(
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
                imageVector = Icons.Rounded.ArrowBack,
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
    }
}


@Composable
private fun QuestionFilters(
    selectedFilter: QuestionListFilter,
    allCount: Int,
    unattemptedCount: Int,
    attemptedCount: Int,
    onFilterSelected: (QuestionListFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        QuestionListFilter.entries.forEach { filter ->
            val count = when (filter) {
                QuestionListFilter.All -> allCount
                QuestionListFilter.Unattempted -> unattemptedCount
                QuestionListFilter.Attempted -> attemptedCount
            }
            val isSelected = selectedFilter == filter

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onFilterSelected(filter) },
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
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
                    }
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${filter.label} ($count)",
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
private fun PracticeQuestionCard(
    question: PracticeQuestionUi,
    onClick: () -> Unit
) {
    val statusColor = when (question.status) {
        QuestionAttemptStatus.Unattempted -> MaterialTheme.colorScheme.primary
        QuestionAttemptStatus.Attempted -> Color(0xFFFF9B32)
        QuestionAttemptStatus.Correct -> Color(0xFF27A860)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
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
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = statusColor.copy(alpha = 0.10f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Q${question.number}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = question.question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(7.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = question.difficulty.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = difficultyColor(question.difficulty),
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "  •  ${question.typeLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = when (question.status) {
                    QuestionAttemptStatus.Unattempted ->
                        Icons.Rounded.RadioButtonUnchecked

                    QuestionAttemptStatus.Attempted,
                    QuestionAttemptStatus.Correct ->
                        Icons.Rounded.CheckCircle
                },
                contentDescription = question.status.name,
                tint = statusColor
            )

            Spacer(modifier = Modifier.width(4.dp))

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Open question",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TopicQuestionsLoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary
        )
    }
}


@Composable
private fun TopicQuestionsErrorContent(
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
            text = "Questions unavailable",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = message,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onRetryClick,
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Try Again")
        }
    }
}

private fun difficultyColor(difficulty: PracticeTopicDifficultyFilter): Color {
    return when (difficulty) {
        PracticeTopicDifficultyFilter.All -> Color(0xFF6B4EFF)
        PracticeTopicDifficultyFilter.Beginner -> Color(0xFF27A860)
        PracticeTopicDifficultyFilter.Intermediate -> Color(0xFFFF9B32)
        PracticeTopicDifficultyFilter.Advanced -> Color(0xFFE4565D)
    }
}
