package com.example.preppilot.presentation.auth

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R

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
    var requestedPhoneNumber by remember { mutableStateOf("") }

    val launchGoogleSignIn = rememberGoogleSignInLauncher(
        onIdTokenReceived = viewModel::submitGoogleSignIn,
        onError = viewModel::onExternalAuthError
    )

    val launchPhoneVerification  = rememberPhoneVerificationLauncher(
        onCodeSent = { verificationId ->
            viewModel.onVerificationIdReceived(verificationId)
            onOtpSent(verificationId, requestedPhoneNumber)
        },
        onVerificationFailed = viewModel::onExternalAuthError,
        onAutoCodeRetrieved = viewModel::onOtpCodeChange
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
            viewModel.submitPhoneNumberForOtp { phoneNumber ->
                requestedPhoneNumber = phoneNumber
                launchPhoneVerification(phoneNumber)
            }
        },
        onGoogleClick = launchGoogleSignIn,
        onEmailClick = onEmailClick,
        onSignupClick = onSignupClick
    )

}

@Composable
private fun PhoneAuthScreen(
    uiState: AuthUiState,
    onBackClick: () ->  Unit,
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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhoneAuthBackButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start)
        )
        PhoneAuthBrandHeader(modifier = Modifier.padding(top = 4.dp))

        Image(
            painter = painterResource(id = R.drawable.login_illustration),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .padding(top = 10.dp),
            contentScale = ContentScale.Crop
        )
        Text(
            text = "Welcome Back!",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(6.dp))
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

        Spacer(modifier = Modifier.height(8.dp))
        PhoneTermsRow(
            checked = uiState.termsAccepted,
            onCheckedChange = onTermsAcceptedChange,
            errorText = uiState.termsError,
            enabled = !uiState.isLoading
        )

        Spacer(modifier = Modifier.height(12.dp))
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

        AuthFooterLink(
            normalText = "New here?",
            actionText = "Sign up",
            onClick = onSignupClick
        )
        Spacer(modifier = Modifier.height(24.dp))

    }
}