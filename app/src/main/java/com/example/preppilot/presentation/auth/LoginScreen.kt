package com.example.preppilot.presentation.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R

@Composable
fun LoginRoute(
    onLoginSuccess: (AuthDestination) -> Unit,
    onSignupClick: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val launchGoogleSignIn = rememberGoogleSignInLauncher(
        onIdTokenReceived = viewModel::submitGoogleSignIn,
        onError = viewModel::onExternalAuthError
    )

    LaunchedEffect(uiState.postAuthDestination) {
        uiState.postAuthDestination?.let { destination ->
            viewModel.resetAuthState()
            onLoginSuccess(destination)
        }
    }

    LoginScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::submitLogin,
        onForgotPasswordClick = viewModel::sendPasswordResetEmail,
        onGoogleClick = launchGoogleSignIn,
        onPhoneClick = {
            viewModel.onExternalAuthError("Phone authentication will be connected in the next step.")
        },
        onSignupClick = onSignupClick
    )
}

@Composable
private fun LoginScreen(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGoogleClick: () -> Unit,
    onPhoneClick: () -> Unit,
    onSignupClick: () -> Unit
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    AuthScreenBackground {
        AuthHeroImage(imageRes = R.drawable.login_illustration)

        AuthFormCard {
            AuthTitleBlock(
                title = "Welcome Back",
                subtitle = "Login to continue your learning journey"
            )

            AuthErrorMessage(message = uiState.errorMessage)
            AuthSuccessMessage(message = uiState.successMessage)

            AuthLabeledTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = "Email",
                placeholder = "Enter your email",
                leadingIcon = R.drawable.ic_email,
                modifier = Modifier.semantics { contentType = ContentType.EmailAddress },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = uiState.emailError != null,
                supportingText = uiState.emailError,
                enabled = !uiState.isLoading
            )

            AuthLabeledTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = "Password",
                placeholder = "Enter your password",
                leadingIcon = R.drawable.ic_lock,
                modifier = Modifier.semantics { contentType = ContentType.Password },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = uiState.passwordError != null,
                supportingText = uiState.passwordError,
                enabled = !uiState.isLoading,
                visualTransformation = if(isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (isPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off
                    IconButton(onClick = {isPasswordVisible = !isPasswordVisible}) {
                        Icon(
                            painter = painterResource(id = image),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ){
                Text(
                    text = "Forgot Password?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(bottom = 24.dp)
                        .clickable {
                            if(!uiState.isLoading){
                                onForgotPasswordClick()
                            }
                        }

                )
            }

            AuthGradientButton(
                text = if (uiState.isLoading) "Logging in..." else "Login",
                onClick = {
                    onLoginClick()
                },
                isLoading = uiState.isLoading
            )
            AuthDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AuthOptionButton(
                    text = "Google",
                    icon = R.drawable.ic_google,
                    onClick = onGoogleClick,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isLoading
                )
                AuthOptionButton(
                    text = "Phone",
                    icon = R.drawable.ic_phone,
                    onClick = onPhoneClick,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isLoading

                )
            }
        }

        AuthFooterLink(
            normalText = "Don't have an account?",
            actionText = "Sign up",
            onClick = onSignupClick
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}