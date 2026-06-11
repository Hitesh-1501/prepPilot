package com.example.preppilot.presentation.auth


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.preppilot.presentation.components.PrepPilotPrimaryButton

@Composable
fun SignupRoute(
    onSignupSuccess: () -> Unit,
    onLoginClick: () -> Unit
) {
    SignupScreen(
        onSignupSuccess = onSignupSuccess,
        onLoginClick = onLoginClick
    )
}

@Composable
private fun SignupScreen(
    onSignupSuccess: () -> Unit,
    onLoginClick: () -> Unit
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
                text = "Create Account",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Signup fields will be added with Firebase Authentication.",
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            PrepPilotPrimaryButton(
                text = "Continue to dashboard",
                onClick = onSignupSuccess
            )
            TextButton(
                onClick = onLoginClick,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text(text = "Already have an account?")
            }
        }
    }
}