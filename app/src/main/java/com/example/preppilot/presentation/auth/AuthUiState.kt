package com.example.preppilot.presentation.auth

data class AuthUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val termsAccepted: Boolean = true,


    val countryCode: String = "+91",
    val phoneNumber: String = "",
    val otpCode: String = "",
    val phoneVerificationId: String? = null,
    val phoneResendToken: Any? = null,
    val resendCountdownSeconds: Int = 0,
    val canResendOtp: Boolean = false,
    val activeAuthMethod: AuthMethod? = null,


    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val termsError: String? = null,
    val phoneNumberError: String? = null,
    val otpCodeError: String? = null,


    val isLoading: Boolean = false,
    val postAuthDestination: AuthDestination? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

fun AuthUiState.fullPhoneNumber(): String {
    return countryCode + phoneNumber.filter(Char::isDigit)
}


enum class AuthMethod {
    Email,
    Google,
    Phone
}
sealed interface AuthDestination {
    data object Dashboard: AuthDestination
    data object ProfileSetup: AuthDestination
}