package com.example.preppilot.presentation.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.components.PrepPilotPrimaryButton
import com.example.preppilot.presentation.theme.PrepPilotWarning


@Composable
fun OnboardingRoute(
    onGetStarted: () -> Unit
) {
    OnboardingScreen(
        onGetStarted = onGetStarted
    )
}


@Composable
private fun OnboardingScreen(
    onGetStarted: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "PrepPilot",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Practice today. Ace tomorrow.",
                modifier = Modifier.padding(top = 8.dp),
                color = PrepPilotWarning,
                style = MaterialTheme.typography.titleSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "AI-powered mock interviews and personalized placement feedback.",
                modifier = Modifier.padding(top = 20.dp, bottom = 32.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            PrepPilotPrimaryButton(
                text = "Get started",
                onClick = onGetStarted
            )
        }
    }
}