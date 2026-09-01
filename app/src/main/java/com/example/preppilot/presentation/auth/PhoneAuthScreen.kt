package com.example.preppilot.presentation.auth

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R
import com.example.preppilot.presentation.theme.PrepPilotTheme

@Composable
fun PhoneAuthRoute(
    onBackClick: () -> Unit,
    onOtpSent: (verificationId: String, phoneNumber: String) -> Unit,
    onEmailClick: () -> Unit,
    onSignupClick: () -> Unit,
    onVerificationSuccess: (AuthDestination) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    val launchGoogleSignIn = rememberGoogleSignInLauncher(
        onIdTokenReceived = viewModel::submitGoogleSignIn,
        onError = viewModel::onExternalAuthError
    )

    LaunchedEffect(uiState.postAuthDestination) {
        uiState.postAuthDestination?.let { destination ->
            viewModel.resetAuthState()
            onVerificationSuccess(destination)
        }
    }
    PhoneAuthScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onPhoneNumberChange = viewModel::onPhoneNumberChange,
        onTermsAcceptedChange = viewModel::onTermsAcceptedChange,
        onSendOtpClick = {
           viewModel.submitPhoneNumberForOtp(
               activity = activity,
               onOtpSent = onOtpSent
           )
        },
        onGoogleClick = launchGoogleSignIn,
        onEmailClick = onEmailClick,
        onSignupClick = onSignupClick
    )

}

@Composable
private fun PhoneAuthScreen(
    uiState: AuthUiState,
    onBackClick: (() -> Unit)? = null,
    onPhoneNumberChange: (String) -> Unit,
    onTermsAcceptedChange: (Boolean) -> Unit,
    onSendOtpClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onEmailClick: () -> Unit,
    onSignupClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhoneAuthTopBar(
            onBackClick = onBackClick,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )

        Image(
            painter = painterResource(id = R.drawable.login_illustration),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentScale = ContentScale.Crop,
            alignment = androidx.compose.ui.BiasAlignment(horizontalBias = 0f, verticalBias = -0.4f)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Welcome Back!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Login to continue your learning journey",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))
            AuthErrorMessage(message = uiState.errorMessage)
            AuthSuccessMessage(message = uiState.successMessage)

            PhoneNumberInputField(
                value = uiState.phoneNumber,
                onValueChange = onPhoneNumberChange,
                errorText = uiState.phoneNumberError,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(10.dp))
            PhoneTermsRow(
                checked = uiState.termsAccepted,
                onCheckedChange = onTermsAcceptedChange,
                errorText = uiState.termsError,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))
            PhoneAuthPrimaryButton(
                text = "Send OTP",
                onClick = onSendOtpClick,
                isLoading = uiState.isLoading,
                enabled = !uiState.isLoading
            )

            AuthDivider()

            PhoneAuthOutlinedAction(
                text = "Continue with Google",
                iconRes = R.drawable.ic_google,
                onClick = onGoogleClick,
                enabled = !uiState.isLoading
            )
            Spacer(modifier = Modifier.height(12.dp))
            PhoneAuthOutlinedAction(
                text = "Continue with Email",
                vectorIcon = Icons.Filled.Email,
                onClick = onEmailClick,
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(16.dp))
            AuthFooterLink(
                normalText = "New here?",
                actionText = "Sign up",
                onClick = onSignupClick
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(name = "Phone Auth Screen - Light", showBackground = true)
@Composable
private fun PhoneAuthScreenLightPreview() {
    PrepPilotTheme(darkTheme = false) {
        PhoneAuthScreen(
            uiState = AuthUiState(
                phoneNumber = "9876543210",
                termsAccepted = true
            ),
            onBackClick = {},
            onPhoneNumberChange = {},
            onTermsAcceptedChange = {},
            onSendOtpClick = {},
            onGoogleClick = {},
            onEmailClick = {},
            onSignupClick = {}
        )
    }
}

@Preview(name = "Phone Auth Screen - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PhoneAuthScreenDarkPreview() {
    PrepPilotTheme(darkTheme = true) {
        PhoneAuthScreen(
            uiState = AuthUiState(
                phoneNumber = "9876543210",
                termsAccepted = true
            ),
            onBackClick = {},
            onPhoneNumberChange = {},
            onTermsAcceptedChange = {},
            onSendOtpClick = {},
            onGoogleClick = {},
            onEmailClick = {},
            onSignupClick = {}
        )
    }
}