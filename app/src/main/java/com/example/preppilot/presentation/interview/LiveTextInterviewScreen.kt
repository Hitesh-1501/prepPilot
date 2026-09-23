package com.example.preppilot.presentation.interview
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel


@Composable
fun LiveTextInterviewRoute(
    onBackClick: () -> Unit,
    onInterviewComplete: () -> Unit,
    sessionViewModel: InterviewSessionViewModel = hiltViewModel()
) {
    val sessionState by sessionViewModel.uiState.collectAsState()

    val onNextQuestion = {
        if (sessionViewModel.nextQuestion()) {
            onInterviewComplete()
        }
    }

    when (sessionState.answerMode) {
        InterviewAnswerMode.Text -> {
            LiveTextInterviewScreen(
                uiState = sessionState,
                onBackClick = onBackClick,
                onAnswerChange = sessionViewModel::updateTextAnswer,
                onPreviousClick = sessionViewModel::previousQuestion,
                onNextClick = onNextQuestion
            )
        }

        InterviewAnswerMode.Voice -> {
            VoiceInterviewRoute(
                sessionState = sessionState,
                onBackClick = onBackClick,
                onPreviousClick = sessionViewModel::previousQuestion,
                onAnswerRecorded = sessionViewModel::saveVoiceAnswer,
                onNextClick = onNextQuestion
            )
        }
        InterviewAnswerMode.Calling -> {
            CallingInterviewRoute(
                sessionState = sessionState,
                onBackClick = onBackClick,
                onEndCallClick = onBackClick,
                onPreviousClick = sessionViewModel::previousQuestion,
                onNextClick = {
                    sessionViewModel.saveCallingAnswer()
                    onNextQuestion()
                }
            )
        }
    }
}

@Composable
private fun LiveTextInterviewScreen(
    uiState: InterviewSessionUiState,
    onBackClick: () -> Unit,
    onAnswerChange: (String) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        LiveInterviewTopBar(
            interviewTitle = uiState.interviewType.title,
            time = uiState.formattedTime,
            onBackClick = onBackClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Question ${uiState.currentQuestionIndex + 1} of ${uiState.totalQuestions}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { uiState.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        )

        Spacer(modifier = Modifier.height(26.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            InterviewQuestionCard(question = uiState.currentQuestion)

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Your Answer",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.currentAnswer,
                onValueChange = onAnswerChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp),
                placeholder = {
                    Text("Type your answer here...")
                },
                shape = RoundedCornerShape(14.dp),
                maxLines = 8
            )

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = "${uiState.currentAnswer.length}/2000",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.20f)
                ),
                onClick = onPreviousClick,
                enabled = !uiState.isFirstQuestion
            ) {
                Text(
                    text = "Previous",
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (uiState.isFirstQuestion) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }

            Button(
                onClick = onNextClick,
                enabled = uiState.currentAnswer.isNotBlank(),
                modifier = Modifier
                    .weight(1.2f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (uiState.isLastQuestion) {
                        "Submit Answer"
                    } else {
                        "Next"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(6.dp))

                Icon(
                    imageVector = Icons.Rounded.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Composable
private fun LiveInterviewTopBar(
    interviewTitle: String,
    time: String,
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
                contentDescription = "Back"
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            text = interviewTitle,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        ) {
            Text(
                text = time,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(
            onClick = { },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = "More options"
            )
        }
    }
}

@Composable
private fun InterviewQuestionCard(question: String) {
    Row(
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        ) {
            Icon(
                imageVector = Icons.Rounded.SmartToy,
                contentDescription = null,
                modifier = Modifier.padding(9.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Surface(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.07f)
        ) {
            Text(
                text = question,
                modifier = Modifier.padding(15.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}