package com.example.preppilot.presentation.practice


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.components.PrepPilotProgressRing
import com.example.preppilot.presentation.theme.PrepPilotPalette

@Composable
fun CategoryTopBar(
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
    }
}

@Composable
fun CategoryProgressCard(
    completedQuestions: Int,
    totalQuestions: Int,
    completionPercent: Int,
    accuracyPercent: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PrepPilotProgressRing(
                progressPercent = completionPercent,
                progressColor = MaterialTheme.colorScheme.primary,
                trackColor = PrepPilotPalette.ProgressTrack,
                modifier = Modifier.size(76.dp),
                strokeWidth = 6.dp
            )

            Spacer(modifier = Modifier.width(18.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(64.dp)
            ) {
                VerticalDivider(
                    modifier = Modifier.height(64.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
                )
            }

            Spacer(modifier = Modifier.width(18.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProgressMetric(
                    label = "Completed",
                    value = "$completedQuestions / $totalQuestions"
                )

                ProgressMetric(
                    label = "Accuracy",
                    value = "$accuracyPercent%"
                )
            }
        }
    }
}

@Composable
private fun ProgressMetric(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DifficultyFilters(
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
                    .clickable { onDifficultySelected(filter) },
                shape = RoundedCornerShape(10.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    1.dp,
                    if (isSelected) {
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
fun PracticeTopicCard(
    topic: PracticeTopicUi,
    onStartClick: () -> Unit
) {
    val accentColor = topic.difficulty.color()
    val isCompleted = topic.progressPercent == 100

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onStartClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = 0.10f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(11.dp),
                color = accentColor.copy(alpha = 0.12f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = topic.icon(),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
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
                    text = "${topic.questionCount} Questions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "${topic.progressPercent}%",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(10.dp))

            TopicPlayButton(
                progressPercent = topic.progressPercent,
                isCompleted = isCompleted,
                accentColor = accentColor,
                onClick = onStartClick
            )
        }
    }
}

@Composable
private fun TopicPlayButton(
    progressPercent: Int,
    isCompleted: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .size(38.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (progressPercent in 1..99) {
                PrepPilotProgressRing(
                    progressPercent = progressPercent,
                    progressColor = accentColor,
                    trackColor = accentColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(38.dp),
                    strokeWidth = 3.dp
                )
            } else {
                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.12f)
                ) {}
            }

            Icon(
                imageVector = if (isCompleted) {
                    Icons.Rounded.Check
                } else {
                    Icons.Rounded.PlayArrow
                },
                contentDescription = if (isCompleted) {
                    "Practice completed"
                } else {
                    "Start ${if (progressPercent > 0) "remaining " else ""}practice"
                },
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
@Composable
fun RecommendationInfoCard(
    description: String,
    reason: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (description.isNotBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium
                )
            }

            if (reason.isNotBlank()) {
                Text(
                    text = "Why this is recommended",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EmptyTopicsContent() {
    Text(
        text = "No topics match this difficulty yet.",
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 28.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}


private fun PracticeTopicUi.icon(): ImageVector {
    return when {
        title.contains("coroutine", ignoreCase = true) -> Icons.Rounded.Route
        title.contains("state", ignoreCase = true) -> Icons.Rounded.Memory
        title.contains("oop", ignoreCase = true) -> Icons.Rounded.AccountTree
        title.contains("array", ignoreCase = true) -> Icons.Rounded.DataObject
        else -> Icons.Rounded.Code
    }
}


private fun PracticeTopicDifficultyFilter.color(): Color {
    return when (this) {
        PracticeTopicDifficultyFilter.All -> PrepPilotPalette.Purple
        PracticeTopicDifficultyFilter.Beginner -> PrepPilotPalette.Green
        PracticeTopicDifficultyFilter.Intermediate -> PrepPilotPalette.Orange
        PracticeTopicDifficultyFilter.Advanced -> Color(0xFFE4565D)
    }
}