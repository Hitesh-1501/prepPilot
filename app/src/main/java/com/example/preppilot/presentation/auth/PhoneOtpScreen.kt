package com.example.preppilot.presentation.auth

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.presentation.theme.PrepPilotTheme


@Composable
fun PhoneOtpRoute(
    verificationId: String,
    phoneNumber: String,
    onBackClick: () -> Unit,
    onEditPhoneClick: () -> Unit,
    onVerificationSuccess: (AuthDestination) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    LaunchedEffect(verificationId,phoneNumber) {
        viewModel.startPhoneOtpVerification(
            verificationId = verificationId,
            phoneNumber = phoneNumber
        )
    }
    LaunchedEffect(uiState.postAuthDestination) {
        uiState.postAuthDestination?.let { destination ->
            viewModel.resetAuthState()
            onVerificationSuccess(destination)
        }
    }
    if (uiState.isLoading && uiState.activeAuthMethod == AuthMethod.Phone) {
        VerifyingOtpContent(onBackClick = onBackClick)
    } else {
        PhoneOtpScreen(
            uiState = uiState,
            phoneNumber = phoneNumber,
            onBackClick = onBackClick,
            onEditPhoneClick = onEditPhoneClick,
            onResendClick = {
                viewModel.resendPhoneOtp(activity)
            },
            onOtpChange = viewModel::onOtpCodeChange,
            onVerifyClick = viewModel::submitPhoneOtp
        )
    }
}

@Composable
private fun PhoneOtpScreen(
    uiState: AuthUiState,
    phoneNumber: String,
    onBackClick: () -> Unit,
    onEditPhoneClick: () -> Unit,
    onOtpChange: (String) -> Unit,
    onResendClick: () -> Unit,
    onVerifyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 22.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PhoneAuthBackButton(
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = "Verify OTP",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = buildAnnotatedString {
                append("We've sent a 6-digit code to\n")
                withStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append(phoneNumber)
                }
                append("  ")
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                    append("Edit")
                }
            },
            modifier = Modifier.clickable { onEditPhoneClick() },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(38.dp))
        OtpIllustration()
        Spacer(modifier = Modifier.height(38.dp))
        AuthErrorMessage(message = uiState.errorMessage)
        OtpCodeInput(
            value = uiState.otpCode,
            onValueChange = onOtpChange,
            isError = uiState.otpCodeError != null,
            enabled = !uiState.isLoading
        )
        if (uiState.otpCodeError != null) {
            Text(
                text = uiState.otpCodeError,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = if (uiState.canResendOtp) {
                "Resend OTP"
            } else {
                "Resend OTP in 00:${uiState.resendCountdownSeconds.toString().padStart(2, '0')}"
            },
            modifier = Modifier.clickable(
                enabled = uiState.canResendOtp && !uiState.isLoading
            ) {
                onResendClick()
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (uiState.canResendOtp) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.weight(1f))
        PhoneAuthPrimaryButton(
            text = "Verify & Login",
            onClick = onVerifyClick,
            enabled = !uiState.isLoading
        )
        Spacer(modifier = Modifier.height(28.dp))

    }
}

@Preview(name = "Light Theme", showBackground = true)
@Composable
private fun PhoneOtpScreenLightPreview() {
    PrepPilotTheme(darkTheme = false) {
        PhoneOtpScreen(
            uiState = AuthUiState(
                otpCode = "1234",
                resendCountdownSeconds = 30,
                canResendOtp = false
            ),
            phoneNumber = "+91 9876543210",
            onBackClick = {},
            onEditPhoneClick = {},
            onOtpChange = {},
            onResendClick = {},
            onVerifyClick = {}
        )
    }
}

@Preview(name = "Dark Theme", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PhoneOtpScreenDarkPreview() {
    PrepPilotTheme(darkTheme = true) {
        PhoneOtpScreen(
            uiState = AuthUiState(
                otpCode = "1234",
                resendCountdownSeconds = 30,
                canResendOtp = false
            ),
            phoneNumber = "+91 98765 43210",
            onBackClick = {},
            onEditPhoneClick = {},
            onOtpChange = {},
            onResendClick = {},
            onVerifyClick = {}
        )
    }
}

@Preview(name = "Verifying OTP - Light", showBackground = true)
@Composable
private fun VerifyingOtpContentLightPreview() {
    PrepPilotTheme(darkTheme = false) {
        VerifyingOtpContent(onBackClick = {})
    }
}

@Preview(name = "Verifying OTP - Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VerifyingOtpContentDarkPreview() {
    PrepPilotTheme(darkTheme = true) {
        VerifyingOtpContent(onBackClick = {})
    }
}