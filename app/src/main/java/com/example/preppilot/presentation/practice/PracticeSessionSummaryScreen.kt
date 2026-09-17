package com.example.preppilot.presentation.practice

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel


@Composable
fun PracticeSessionSummaryRoute(
    onBackClick: () -> Unit,
    onBackToPracticeClick: () -> Unit,
    viewModel: PracticeSessionSummaryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState) {
        PracticeSessionSummaryUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }

        is PracticeSessionSummaryUiState.Error -> {
            SummaryErrorContent(
                message = (uiState as PracticeSessionSummaryUiState.Error).message,
                onRetryClick = viewModel::loadSummary
            )
        }

        is PracticeSessionSummaryUiState.Content -> {
            PracticeSessionSummaryScreen(
                summary = (uiState as PracticeSessionSummaryUiState.Content).summary,
                onBackClick = onBackClick,
                onBackToPracticeClick = onBackToPracticeClick
            )
        }
    }
}

@Composable
private fun PracticeSessionSummaryScreen(
    summary: PracticeSessionSummaryUi,
    onBackClick: () -> Unit,
    onBackToPracticeClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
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
                    contentDescription = "Back"
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Session Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            SummaryCelebrationCard(
                topicTitle = summary.topicTitle
            )

            Spacer(modifier = Modifier.height(14.dp))

            SummaryStatsRow(summary = summary)

            Spacer(modifier = Modifier.height(16.dp))

            SummaryInfoRow(
                leftTitle = "Time Taken",
                leftValue = summary.timeTaken,
                leftIcon = Icons.Rounded.Timer,
                rightTitle = "Avg. Time / Q",
                rightValue = summary.averageTimePerQuestion,
                rightIcon = Icons.Rounded.CheckCircle
            )

            Spacer(modifier = Modifier.height(18.dp))

            DifficultySummaryCard(
                results = summary.difficultyResults
            )

            Spacer(modifier = Modifier.height(18.dp))

            ImprovementTopicsCard(
                topics = summary.improvementTopics
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        Button(
            onClick = onBackToPracticeClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Back to Practice",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SummaryCelebrationCard(topicTitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier.size(62.dp),
                shape = CircleShape,
                color = Color(0xFFFFC34D).copy(alpha = 0.18f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                        tint = Color(0xFFFFA800)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Great work!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "You completed the $topicTitle practice session.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SummaryStatsRow(summary: PracticeSessionSummaryUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SummaryStatItem(
            modifier = Modifier.weight(1f),
            value = summary.totalQuestions.toString(),
            label = "Questions",
            color = MaterialTheme.colorScheme.primary
        )
        SummaryStatItem(
            modifier = Modifier.weight(1f),
            value = summary.correctAnswers.toString(),
            label = "Correct",
            color = Color(0xFF22A65A)
        )
        SummaryStatItem(
            modifier = Modifier.weight(1f),
            value = summary.incorrectAnswers.toString(),
            label = "Incorrect",
            color = Color(0xFFE4575F)
        )
        SummaryStatItem(
            modifier = Modifier.weight(1f),
            value = "${summary.accuracyPercent}%",
            label = "Score",
            color = Color(0xFF4C71E8)
        )
    }
}

@Composable
private fun SummaryStatItem(
    modifier: Modifier,
    value: String,
    label: String,
    color: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.08f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 13.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryInfoRow(
    leftTitle: String,
    leftValue: String,
    leftIcon: androidx.compose.ui.graphics.vector.ImageVector,
    rightTitle: String,
    rightValue: String,
    rightIcon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryInfoCard(
            modifier = Modifier.weight(1f),
            title = leftTitle,
            value = leftValue,
            icon = leftIcon
        )
        SummaryInfoCard(
            modifier = Modifier.weight(1f),
            title = rightTitle,
            value = rightValue,
            icon = rightIcon
        )
    }
}


@Composable
private fun SummaryInfoCard(
    modifier: Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(9.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DifficultySummaryCard(
    results: List<DifficultyResultUi>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Performance by Difficulty",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            results.forEachIndexed { index, result ->
                Spacer(modifier = Modifier.height(if (index == 0) 15.dp else 13.dp))

                val progressColor = when (result.title) {
                    "Easy" -> Color(0xFF22A65A)
                    "Medium" -> Color(0xFFFFA629)
                    else -> Color(0xFFE4575F)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = result.title,
                        modifier = Modifier.width(60.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )

                    LinearProgressIndicator(
                        progress = { result.progressPercent / 100f },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp),
                        color = progressColor,
                        trackColor = progressColor.copy(alpha = 0.12f)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "${result.completedQuestions}/${result.totalQuestions}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = progressColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ImprovementTopicsCard(topics: List<String>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Keep Improving",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                topics.forEach { topic ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                    ) {
                        Text(
                            text = topic,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryErrorContent(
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
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = null,
            tint = Color(0xFFE4575F)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Summary unavailable",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onRetryClick) {
            Text("Try Again")
        }
    }
}