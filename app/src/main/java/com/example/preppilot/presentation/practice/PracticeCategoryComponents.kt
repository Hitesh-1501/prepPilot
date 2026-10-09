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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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