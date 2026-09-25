package com.example.preppilot.presentation.interview

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

private val AnalysisBackground = Color(0xFF11082D)

@Composable
fun InterviewAnalysisRoute(
    onBackClick: () -> Unit,
    onAnalysisComplete: () -> Unit,
    viewModel: InterviewAnalysisViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) {
            delay(700.milliseconds)
            onAnalysisComplete()
        }
    }

    InterviewAnalysisScreen(
        uiState = uiState,
        onBackClick = onBackClick
    )
}

@Composable
private fun InterviewAnalysisScreen(
    uiState: InterviewAnalysisUiState,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AnalysisBackground)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = "AI is analyzing\nyour interview...",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(44.dp))

            AnalysisOrb()

            Spacer(modifier = Modifier.height(42.dp))

            AnalysisSteps(
                completedStepCount = uiState.completedStepCount
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "This will take a few seconds...",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
private fun AnalysisOrb() {
    val transition = rememberInfiniteTransition(label = "analysisOrb")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1_200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbScale"
    )

    Box(
        modifier = Modifier
            .size(210.dp)
            .scale(scale),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFF8A6CFF).copy(alpha = 0.13f),
                radius = size.minDimension / 2f
            )
            drawCircle(
                color = Color(0xFF8A6CFF).copy(alpha = 0.18f),
                radius = size.minDimension / 2.8f
            )
        }

        Surface(
            modifier = Modifier.size(112.dp),
            shape = CircleShape,
            color = Color(0xFF6B4EFF)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = null,
                    modifier = Modifier.size(74.dp)
                )
            }
        }
    }
}

@Composable
private fun AnalysisSteps(
    completedStepCount: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.06f),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            interviewAnalysisSteps.forEachIndexed { index, title ->
                val completed = index < completedStepCount
                val current = index == completedStepCount

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                        tint = when {
                            completed -> Color(0xFF35C56B)
                            current -> Color(0xFF9C82FF)
                            else -> Color.White.copy(alpha = 0.25f)
                        }
                    )

                    Spacer(modifier = Modifier.width(11.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (completed) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.58f)
                        }
                    )
                }

                if (index != interviewAnalysisSteps.lastIndex) {
                    Spacer(modifier = Modifier.height(15.dp))
                }
            }
        }
    }
}