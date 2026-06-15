package com.preppilot.app.presentation.auth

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
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R
import com.example.preppilot.presentation.auth.AuthDivider
import com.example.preppilot.presentation.auth.AuthFooterLink
import com.example.preppilot.presentation.auth.AuthFormCard
import com.example.preppilot.presentation.auth.AuthGradientButton
import com.example.preppilot.presentation.auth.AuthHeroImage
import com.example.preppilot.presentation.auth.AuthLabeledTextField
import com.example.preppilot.presentation.auth.AuthOptionButton
import com.example.preppilot.presentation.auth.AuthScreenBackground
import com.example.preppilot.presentation.auth.AuthTitleBlock
import com.example.preppilot.presentation.auth.AuthUiState
import com.example.preppilot.presentation.auth.AuthViewModel

@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onSignupClick: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated) {
            viewModel.resetAuthState()
            onLoginSuccess()
        }
    }

    LoginScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::continueAsPlaceHolderUser,
        onSignupClick = onSignupClick
    )
}

@Composable
private fun LoginScreen(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onSignupClick: () -> Unit
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    AuthScreenBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                AuthHeroImage()
            }

            AuthFormCard(
                modifier = Modifier.offset(y = (-88).dp)
            ) {
                AuthTitleBlock(
                    title = "Welcome Back",
                    subtitle = "Login to continue your learning journey"
                )

                AuthLabeledTextField(
                    value = uiState.email,
                    onValueChange = onEmailChange,
                    label = "Email",
                    placeholder = "Enter your email",
                    leadingIcon = R.drawable.ic_email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(22.dp))

                AuthLabeledTextField(
                    value = uiState.password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    placeholder = "Enter your password",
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

                TextButton(
                    onClick = { },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = "Forgot Password?",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                AuthGradientButton(
                    text = if (uiState.isLoading) "Please wait..." else "Login",
                    onClick = onLoginClick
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
                normalText = "Don't have an account?",
                actionText = "Sign up",
                onClick = onSignupClick
            )
        }
    }
}