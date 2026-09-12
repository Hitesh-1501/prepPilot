package com.example.preppilot.presentation.practice

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

private val EvaluationBackground = Color(0xFF11082D)
private val EvaluationPurple = Color(0xFF7A4DFF)
private val EvaluationLightPurple = Color(0xFFC5B2FF)
private val EvaluationSuccess = Color(0xFF48D597)


@Composable
fun AnswerEvaluationRoute(
    onBackClick: () -> Unit,
    onFeedbackClick: () -> Unit,
    viewModel: AnswerEvaluationViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    AnswerEvaluationScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onFeedbackClick = onFeedbackClick
    )
}

@Composable
private fun AnswerEvaluationScreen(
    uiState: AnswerEvaluationUiState,
    onBackClick: () -> Unit,
    onFeedbackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EvaluationBackground)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "AI is analyzing\nyour answer...",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        EvaluationAnimation(
            isComplete = uiState.isComplete
        )

        Spacer(modifier = Modifier.height(42.dp))

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            evaluationSteps.forEachIndexed { index, label ->
                EvaluationProgressRow(
                    label = label,
                    isCompleted = index < uiState.completedStepCount,
                    isCurrent = !uiState.isComplete &&
                            index == uiState.completedStepCount
                )

                if (index != evaluationSteps.lastIndex) {
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        if (uiState.isComplete) {
            Text(
                text = "Your feedback is ready",
                style = MaterialTheme.typography.titleMedium,
                color = EvaluationSuccess,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onFeedbackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EvaluationPurple,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "View Feedback",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Text(
                text = "This will take a few seconds...",
                style = MaterialTheme.typography.bodyMedium,
                color = EvaluationLightPurple,
                textAlign = TextAlign.Center
            )
        }
    }
}


@Composable
private fun EvaluationAnimation(
    isComplete: Boolean
) {
    val transition = rememberInfiniteTransition(label = "evaluation_animation")

    val outerScale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1_500,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outer_scale"
    )

    val middleScale by transition.animateFloat(
        initialValue = 1.04f,
        targetValue = 0.94f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1_250,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "middle_scale"
    )

    Box(
        modifier = Modifier.size(230.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .size(226.dp)
                .scale(outerScale),
            shape = CircleShape,
            color = EvaluationPurple.copy(alpha = 0.07f)
        ) {}

        Surface(
            modifier = Modifier
                .size(186.dp)
                .scale(middleScale),
            shape = CircleShape,
            color = EvaluationPurple.copy(alpha = 0.12f)
        ) {}

        Surface(
            modifier = Modifier.size(146.dp),
            shape = CircleShape,
            color = EvaluationPurple.copy(alpha = 0.22f)
        ) {}

        Surface(
            modifier = Modifier.size(108.dp),
            shape = CircleShape,
            color = if (isComplete) EvaluationSuccess else EvaluationPurple
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isComplete) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.AutoAwesome
                    },
                    contentDescription = null,
                    modifier = Modifier.size(54.dp),
                    tint = Color.White
                )
            }
        }
    }
}
@Composable
private fun EvaluationProgressRow(
    label: String,
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    val color = when {
        isCompleted -> EvaluationSuccess
        isCurrent -> EvaluationPurple
        else -> EvaluationLightPurple.copy(alpha = 0.45f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isCurrent) {
            EvaluationPurple.copy(alpha = 0.12f)
        } else {
            Color.Transparent
        }
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isCurrent) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = EvaluationPurple,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = if (isCompleted) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    modifier = Modifier.size(21.dp),
                    tint = color
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}