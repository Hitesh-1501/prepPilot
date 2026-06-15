package com.example.preppilot.presentation.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R

@Composable
fun SignupRoute(
    onSignupSuccess: () -> Unit,
    onLoginClick: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            viewModel.resetAuthState()
            onSignupSuccess()
        }
    }

    SignupScreen(
        uiState = uiState,
        onFullNameChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onContinueClick = viewModel::continueAsPlaceHolderUser,
        onLoginClick = onLoginClick
    )
}

@Composable
private fun SignupScreen(
    uiState: AuthUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onContinueClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var termsAccepted by remember { mutableStateOf(true) }

    AuthScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(370.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                AuthHeroImage()
            }

            AuthFormCard(
                modifier = Modifier.offset(y = (-82).dp)
            ) {
                AuthTitleBlock(
                    title = "Create Account",
                    subtitle = "Start your learning journey today"
                )

                AuthLabeledTextField(
                    value = uiState.fullName,
                    onValueChange = onFullNameChange,
                    label = "Full Name",
                    placeholder = "Enter your full name",
                    leadingIcon = R.drawable.ic_email
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthLabeledTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email",
                    placeholder = "Enter your email",
                    leadingIcon = R.drawable.ic_email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthLabeledTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    placeholder = "Create a password",
                    leadingIcon = R.drawable.ic_lock,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (isPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_eye),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.62f)
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                AuthLabeledTextField(
                    value = uiState.confirmPassword,
                    onValueChange = onConfirmPasswordChange,
                    label = "Confirm Password",
                    placeholder = "Confirm your password",
                    leadingIcon = R.drawable.ic_lock,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (isConfirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_eye),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.62f)
                            )
                        }
                    }
                )

                TermsAgreementRow(
                    checked = termsAccepted,
                    onCheckedChange = { termsAccepted = it }
                )

                AuthGradientButton(
                    text = if (uiState.isLoading) {
                        "Please wait..."
                    } else {
                        "Continue with Phone Number"
                    },
                    leadingIcon = R.drawable.ic_phone,
                    onClick = onContinueClick
                )

                AuthDivider()

                Row(modifier = Modifier.fillMaxWidth()) {
                    AuthOptionButton(
                        text = "Continue with Google",
                        icon = R.drawable.ic_google,
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    AuthOptionButton(
                        text = "Continue with Phone",
                        icon = R.drawable.ic_phone,
                        onClick = { },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            AuthFooterLink(
                normalText = "Already have an account?",
                actionText = "Login",
                onClick = onLoginClick
            )
        }
    }
}