package com.example.preppilot.presentation.interview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R

@Composable
fun InterviewReadyRoute(
    onBackClick: () -> Unit,
    onStartInterviewClick: (InterviewReadyUiState) -> Unit,
    viewModel: InterviewReadyViewModel = hiltViewModel()
) {
    InterviewReadyScreen(
        uiState = viewModel.uiState,
        onBackClick = onBackClick,
        onStartInterviewClick = {
            onStartInterviewClick(viewModel.uiState)
        }
    )
}

@Composable
private fun InterviewReadyScreen(
    uiState: InterviewReadyUiState,
    onBackClick: () -> Unit,
    onStartInterviewClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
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

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.ready_to_go_illustration),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .padding(horizontal = 30.dp)
            )

            Text(
                text = "Ready to Start?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Here's your interview configuration",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(22.dp))

            InterviewConfigurationCard(uiState)

            Spacer(modifier = Modifier.height(20.dp))
        }

        Button(
            onClick = onStartInterviewClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "Start Interview",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun InterviewConfigurationCard(
    uiState: InterviewReadyUiState
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            ConfigurationRow(
                icon = Icons.Rounded.ChatBubbleOutline,
                title = "Interview Type",
                value = uiState.interviewType.title
            )

            ConfigurationRow(
                icon = Icons.Rounded.WorkOutline,
                title = "Job Role",
                value = uiState.targetJobRole
            )

            ConfigurationRow(
                icon = Icons.Rounded.Checklist,
                title = "Difficulty",
                value = uiState.difficulty.name
            )

            ConfigurationRow(
                icon = Icons.Rounded.Forum,
                title = "Questions",
                value = "${uiState.questionCount} Questions"
            )

            if (uiState.focusAreas.isNotEmpty()) {
                ConfigurationRow(
                    icon = Icons.Rounded.Forum,
                    title = "Focus Areas",
                    value = uiState.focusAreas.joinToString()
                )
            }

            ConfigurationRow(
                icon = Icons.Rounded.ChatBubbleOutline,
                title = "Answer Mode",
                value = uiState.answerMode.name
            )

            ConfigurationRow(
                icon = Icons.Rounded.AccessTime,
                title = "Time Limit",
                value = "${uiState.durationMinutes} Minutes"
            )

            ConfigurationRow(
                icon = Icons.Rounded.Save,
                title = "Save Session",
                value = if (uiState.saveSession) "Enabled" else "Disabled",
                showDivider = false
            )
        }
    }
}

@Composable
private fun ConfigurationRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(30.dp),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(7.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(11.dp))

            Text(
                text = title,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                modifier = Modifier.width(142.dp),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2
            )
        }

        if (showDivider) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 16.dp)
            )
        }
    }
}