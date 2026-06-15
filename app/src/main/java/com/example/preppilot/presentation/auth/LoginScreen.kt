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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.presentation.components.PrepPilotPrimaryButton


@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onSignupClick: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated){
            viewModel.resetAuthState()
            onLoginSuccess()
        }
    }

    LoginScreen(
        uiState = uiState,
        onContinueClick = viewModel::continueAsPlaceHolderUser,
        onSignupClick = onSignupClick
    )
}

@Composable
private fun LoginScreen(
    uiState: AuthUiState,
    onContinueClick: () -> Unit,
    onSignupClick: () -> Unit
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
                text = "Login",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Authentication fields will be added in the next phase.",
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            PrepPilotPrimaryButton(
                text = if (uiState.isLoading) "Please wait..." else "Continue to dashboard",
                onClick = onContinueClick,
                enabled = !uiState.isLoading
            )
            TextButton(
                onClick = onSignupClick,
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Text(text = "Create new account")
            }
        }
    }
}

@Composable
private fun AuthOptionButton(
    text: String,
    leadingIcon: @Composable () -> Unit,
    onClick: () -> Unit
) {

}