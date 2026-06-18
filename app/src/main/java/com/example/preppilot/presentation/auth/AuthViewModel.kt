package com.example.preppilot.presentation.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update {
            it.copy(
                fullName = value,
                fullNameError = null,
                errorMessage = null
            )
        }
    }

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                errorMessage = null
            )
        }
    }


    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                errorMessage = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                errorMessage = null
            )
        }
    }

    fun onTermsAcceptedChange(value: Boolean) {
        _uiState.update {
            it.copy(
                termsAccepted = value,
                termsError = null,
                errorMessage = null
            )
        }
    }

    fun submitLogin() {
        val state = _uiState.value
        val emailError = validateEmail(state.email)
        val passwordError = validatePassword(state.password)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    isAuthenticated = false
                )
            }
            return
        }

        continueAsPlaceHolderUser()
    }

    fun submitSignup() {
        val state = _uiState.value

        val fullNameError = validateFullName(state.fullName)
        val emailError = validateEmail(state.email)
        val passwordError = validatePassword(state.password)
        val confirmPasswordError = validateConfirmPassword(state.password, state.confirmPassword)
        val termsError = if (!state.termsAccepted) {
            "Please accept the terms and privacy policy"
        } else {
            null
        }

        if(
            fullNameError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null ||
            termsError != null ) {

            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    termsError = termsError,
                    isAuthenticated = false
                )
            }
            return
        }
        continueAsPlaceHolderUser()
    }

    private fun validateFullName(value: String): String? {
        return when {
            value.trim().isEmpty() -> "Full name is required"
            value.trim().length < 2 -> "Enter a valid full name"
            else -> null
        }
    }


    private fun validateEmail(value: String): String? {
        return when {
            value.trim().isEmpty() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(value.trim()).matches() -> "Enter a valid email"
            else -> null
        }
    }

    private fun validatePassword(
        password: String
    ): String? {
        return when {
            password.isEmpty() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    private fun validateConfirmPassword(
        password: String,
        confirmPassword: String
    ): String? {
        return when {
            confirmPassword.isEmpty() -> "Confirm password is required"
            confirmPassword != password -> "Passwords do not match"
            else -> null
        }
    }

    fun continueAsPlaceHolderUser() {
        _uiState.update {
            it.copy(
                isLoading = false,
                isAuthenticated = true,
                errorMessage = null
            )
        } }

    fun resetAuthState() {
        _uiState.update {
            it.copy(
                isLoading = false,
                isAuthenticated = false,
                errorMessage = null
            )
        }
    }
}