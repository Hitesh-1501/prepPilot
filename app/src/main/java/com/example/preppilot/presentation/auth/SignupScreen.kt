package com.example.preppilot.presentation.auth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.R

@Composable
fun SignupRoute(
    onSignupSuccess: (AuthDestination) -> Unit,
    onLoginClick: () -> Unit,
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
            onSignupSuccess(destination)
        }
    }

    SignupScreen(
        uiState = uiState,
        onFullNameChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onSubmitSignup = viewModel::submitSignup,
        onGoogleClick = launchGoogleSignIn,
        onPhoneClick = {
            viewModel.onExternalAuthError("Phone authentication will be connected in the next step.")
        },
        onLoginClick = onLoginClick,
        onTermsAcceptedChange = viewModel::onTermsAcceptedChange
    )
}

@Composable
private fun SignupScreen(
    uiState: AuthUiState,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmitSignup: () -> Unit,
    onGoogleClick: () -> Unit,
    onPhoneClick: () -> Unit,
    onLoginClick: () -> Unit,
    onTermsAcceptedChange: (Boolean) -> Unit,
) {
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    AuthScreenBackground {
        AuthHeroImage(imageRes = R.drawable.login_illustration)
        AuthFormCard {
            AuthTitleBlock(
                title = "Create an Account",
                subtitle = "Start your learning journey today"
            )

            AuthErrorMessage(message = uiState.errorMessage)

            AuthLabeledTextField(
                value = uiState.fullName,
                onValueChange = onFullNameChange,
                label = "Full Name",
                placeholder = "Enter your full name",
                leadingIcon = R.drawable.ic_user,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                isError = uiState.fullNameError != null,
                supportingText = uiState.fullNameError,
                enabled = !uiState.isLoading
            )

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
                placeholder = "Create a password",
                leadingIcon = R.drawable.ic_lock,
                modifier = Modifier.semantics { contentType = ContentType.NewPassword },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = uiState.passwordError != null,
                supportingText = uiState.passwordError,
                enabled = !uiState.isLoading,
                trailingIcon = {
                    val image = if (isPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off
                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                        Icon(
                            painter = painterResource(id = image),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
            AuthLabeledTextField(
                value = uiState.confirmPassword ,
                onValueChange = onConfirmPasswordChange,
                label = "Confirm Password",
                placeholder = "Confirm your password",
                leadingIcon = R.drawable.ic_lock,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = uiState.confirmPasswordError != null,
                supportingText = uiState.confirmPasswordError,
                enabled = !uiState.isLoading,
                trailingIcon = {
                    val image = if (isConfirmPasswordVisible) R.drawable.ic_eye else R.drawable.ic_eye_off
                    IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                        Icon(
                            painter = painterResource(id = image),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
            TermsAgreementRow(
                checked = uiState.termsAccepted,
                onCheckedChange = onTermsAcceptedChange,
                errorText = uiState.termsError
            )

            AuthGradientButton(
                text = if (uiState.isLoading) "Signing Up..." else "Sign Up",
                onClick = {
                    onSubmitSignup()
                },
                isLoading = uiState.isLoading
            )

            AuthDivider()

            AuthOptionButton(
                text = "Continue with Phone Number",
                icon = R.drawable.ic_phone,
                onClick = onPhoneClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )

            Spacer(modifier = Modifier.height(12.dp))


            AuthOptionButton(
                text = "Continue with Google",
                icon = R.drawable.ic_google,
                onClick = onGoogleClick,
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isLoading
            )
        }
        AuthFooterLink(
            normalText = "Already have an account?",
            actionText = "Login",
            onClick = onLoginClick
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}