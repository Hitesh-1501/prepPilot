package com.example.preppilot.presentation.interview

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.KeyboardVoice
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun CallingInterviewRoute(
    sessionState: InterviewSessionUiState,
    onBackClick: () -> Unit,
    onEndCallClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: CallingInterviewViewModel = hiltViewModel()
) {
    val callingState by viewModel.uiState.collectAsState()

    CallingInterviewScreen(
        sessionState = sessionState,
        callingState = callingState,
        onBackClick = onBackClick,
        onEndCallClick = onEndCallClick,
        onMuteClick = viewModel::toggleMute,
        onSpeakerClick = viewModel::toggleSpeaker,
        onPreviousClick = onPreviousClick,
        onNextClick = onNextClick
    )
}

@Composable
private fun CallingInterviewScreen(
    sessionState: InterviewSessionUiState,
    callingState: CallingInterviewUiState,
    onBackClick: () -> Unit,
    onEndCallClick: () -> Unit,
    onMuteClick: () -> Unit,
    onSpeakerClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF11082D))
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.White.copy(alpha = 0.12f)
            ) {
                Text(
                    text = sessionState.formattedTime,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Surface(
            modifier = Modifier.size(190.dp),
            shape = CircleShape,
            color = Color(0xFF6B4EFF).copy(alpha = 0.16f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Surface(
                    modifier = Modifier.size(138.dp),
                    shape = CircleShape,
                    color = Color(0xFF6B4EFF).copy(alpha = 0.36f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SmartToy,
                            contentDescription = null,
                            modifier = Modifier.size(74.dp),
                            tint = Color.White
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "AI Interviewer",
            style = androidx.compose.material3.MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = sessionState.interviewType.title,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.70f)
        )

        Spacer(modifier = Modifier.weight(1f))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = Color.White.copy(alpha = 0.10f)
        ) {
            Column(modifier = Modifier.padding(15.dp)) {
                Text(
                    text = "Question ${sessionState.currentQuestionIndex + 1} of ${sessionState.totalQuestions}",
                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.65f)
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = sessionState.currentQuestion,
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CallAction(
                icon = if (callingState.isMuted) {
                    Icons.Rounded.MicOff
                } else {
                    Icons.Rounded.KeyboardVoice
                },
                label = if (callingState.isMuted) "Unmute" else "Mute",
                color = Color(0xFF30264F),
                onClick = onMuteClick
            )

            CallAction(
                icon = Icons.Rounded.CallEnd,
                label = "End Call",
                color = Color(0xFFE94A5A),
                onClick = onEndCallClick
            )

            CallAction(
                icon = Icons.Rounded.VolumeUp,
                label = "Speaker",
                color = if (callingState.isSpeakerEnabled) {
                    Color(0xFF6B4EFF)
                } else {
                    Color(0xFF30264F)
                },
                onClick = onSpeakerClick
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onPreviousClick,
                enabled = !sessionState.isFirstQuestion,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Previous")
            }

            Button(
                onClick = onNextClick,
                modifier = Modifier
                    .weight(1.2f)
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (sessionState.isLastQuestion) {
                        "Submit Answer"
                    } else {
                        "Next"
                    }
                )
            }
        }
    }
}

@Composable
private fun CallAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(58.dp),
            shape = CircleShape,
            color = color,
            onClick = onClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f)
        )
    }
}