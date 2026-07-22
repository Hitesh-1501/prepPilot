package com.example.preppilot.presentation.auth

data class AuthUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = true,

    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val termsError: String? = null,


    val isLoading: Boolean = false,
    val postAuthDestination: AuthDestination? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

sealed interface AuthDestination {
    data object Dashboard: AuthDestination
    data object ProfileSetup: AuthDestination
}