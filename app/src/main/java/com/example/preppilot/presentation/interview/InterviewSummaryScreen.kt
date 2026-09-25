package com.example.preppilot.presentation.interview

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun InterviewSummaryRoute(
    onBackClick: () -> Unit,
    onDetailedFeedbackClick: () -> Unit,
    onBackToDashboardClick: () -> Unit,
    viewModel: InterviewSummaryViewModel = hiltViewModel()
) {
    InterviewSummaryScreen(
        uiState = viewModel.uiState,
        onBackClick = onBackClick,
        onDetailedFeedbackClick = onDetailedFeedbackClick,
        onBackToDashboardClick = onBackToDashboardClick
    )
}

@Composable
private fun InterviewSummaryScreen(
    uiState: InterviewSummaryUiState,
    onBackClick: () -> Unit,
    onDetailedFeedbackClick: () -> Unit,
    onBackToDashboardClick: () -> Unit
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
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                text = "Interview Summary",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(48.dp))
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            SummaryCelebration()

            Spacer(modifier = Modifier.height(18.dp))

            SummaryStatistics(uiState)

            Spacer(modifier = Modifier.height(14.dp))

            SummaryTimeCard(uiState)

            Spacer(modifier = Modifier.height(18.dp))

            TopicPerformanceCard(uiState.performanceTopics)

            Spacer(modifier = Modifier.height(22.dp))
        }

        Button(
            onClick = onDetailedFeedbackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "View Detailed Feedback",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
            ),
            onClick = onBackToDashboardClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "Back to Dashboard",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SummaryCelebration() {
    Surface(
        modifier = Modifier.size(78.dp),
        shape = CircleShape,
        color = Color(0xFFFFC34D).copy(alpha = 0.16f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Rounded.EmojiEvents,
                contentDescription = null,
                modifier = Modifier.size(43.dp),
                tint = Color(0xFFFFA800)
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "Great work!",
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.ExtraBold
    )

    Spacer(modifier = Modifier.height(5.dp))

    Text(
        text = "You completed your mock interview successfully.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun SummaryStatistics(uiState: InterviewSummaryUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryStat(
            modifier = Modifier.weight(1f),
            value = uiState.totalQuestions.toString(),
            label = "Questions",
            color = MaterialTheme.colorScheme.primary
        )

        SummaryStat(
            modifier = Modifier.weight(1f),
            value = uiState.correctAnswers.toString(),
            label = "Correct",
            color = Color(0xFF22A65A)
        )

        SummaryStat(
            modifier = Modifier.weight(1f),
            value = uiState.incorrectAnswers.toString(),
            label = "Incorrect",
            color = Color(0xFFE4575F)
        )

        SummaryStat(
            modifier = Modifier.weight(1f),
            value = "${uiState.overallScore}%",
            label = "Score",
            color = Color(0xFF3A75E8)
        )
    }
}

@Composable
private fun SummaryStat(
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
private fun SummaryTimeCard(uiState: InterviewSummaryUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
        )
    ) {
        Row(
            modifier = Modifier.padding(15.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SummaryTimeItem(
                modifier = Modifier.weight(1f),
                label = "Time Taken",
                value = uiState.timeTaken
            )

            SummaryTimeItem(
                modifier = Modifier.weight(1f),
                label = "Avg. Time / Question",
                value = uiState.averageTimePerQuestion
            )
        }
    }
}

@Composable
private fun SummaryTimeItem(
    modifier: Modifier,
    label: String,
    value: String
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TopicPerformanceCard(
    topics: List<InterviewPerformanceTopic>
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.QueryStats,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Performance by Topic",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            topics.forEachIndexed { index, topic ->
                Spacer(modifier = Modifier.height(if (index == 0) 16.dp else 13.dp))

                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { topic.score / 100f },
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp),
                        color = scoreColor(topic.score),
                        trackColor = scoreColor(topic.score).copy(alpha = 0.12f)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "${topic.score}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = scoreColor(topic.score)
                    )
                }
            }
        }
    }
}

private fun scoreColor(score: Int): Color {
    return when {
        score >= 85 -> Color(0xFF22A65A)
        score >= 70 -> Color(0xFF3A75E8)
        score >= 55 -> Color(0xFFFF9A32)
        else -> Color(0xFFE4575F)
    }
}