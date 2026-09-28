package com.example.preppilot.presentation.auth

import android.app.Activity
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.auth.PhoneAuthCallbacks
import com.example.preppilot.domain.repository.auth.PhoneAuthRepository
import com.example.preppilot.domain.repository.user.UserAccountRepository
import com.example.preppilot.domain.usecase.profile.IsProfileCompletedUseCase
import com.google.firebase.auth.FirebaseAuthException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val phoneAuthRepository: PhoneAuthRepository,
    private val userAccountRepository: UserAccountRepository,
    private val isProfileCompletedUseCase: IsProfileCompletedUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    private var resendOtpTimeJob: Job? = null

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
                errorMessage = null,
                successMessage = null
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

    fun onPhoneNumberChange(value: String) {
        _uiState.update {
            it.copy(
                phoneNumber = value.filter(Char::isDigit).take(10),
                phoneNumberError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onOtpCodeChange(value: String) {
        _uiState.update {
            it.copy(
                otpCode = value.filter(Char::isDigit).take(6),
                otpCodeError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun submitPhoneNumberForOtp(
        activity: Activity?,
        onOtpSent: (verificationId: String, phoneNumber: String) -> Unit
    ) {
        val state = _uiState.value
        val phoneError = validatePhoneNumber(state.phoneNumber)
        val termsError = if (!state.termsAccepted) {
            "Please accept the terms and privacy policy"
        } else {
            null
        }

        if (activity == null) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "Unable to start phone verification. Please reopen the app and try again."
                )
            }
            return
        }

        if (phoneError != null || termsError != null) {
            _uiState.update {
                it.copy(
                    phoneNumberError = phoneError,
                    termsError = termsError,
                    postAuthDestination = null,
                    errorMessage = null,
                    successMessage = null
                )
            }
            return
        }

        val formattedPhoneNumber = state.fullPhoneNumber()

        _uiState.update {
            it.copy(
                activeAuthMethod = AuthMethod.Phone,
                isLoading = true,
                phoneNumberError = null,
                termsError = null,
                errorMessage = null,
                successMessage = null
            )
        }
        sendPhoneOtp(
            activity = activity,
            phoneNumber = formattedPhoneNumber,
            resendToken = null,
            onOtpSent = onOtpSent
        )

    }


    fun onVerificationIdReceived(verificationId: String) {
        _uiState.update {
            it.copy(
                phoneVerificationId = verificationId,
                activeAuthMethod = AuthMethod.Phone,
                isLoading = false,
                errorMessage = null,
                successMessage = "OTP sent successfully"
            )
        }
    }

    fun startPhoneOtpVerification(
        verificationId: String,
        phoneNumber: String
    ) {
        _uiState.update {
            it.copy(
                phoneVerificationId = verificationId,
                phoneNumber = phoneNumber.filter(Char::isDigit).takeLast(10),
                activeAuthMethod = AuthMethod.Phone,
                isLoading = false,
                errorMessage = null,
                successMessage = "OTP sent successfully"
            )
        }
    }

    fun onExternalAuthError(message: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                postAuthDestination = null,
                errorMessage = message,
                successMessage = null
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
                    postAuthDestination = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeAuthMethod = AuthMethod.Email,
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = authRepository.loginWithEmailAndPassword(
                email = state.email.trim(),
                password = state.password
            )
            result.fold(
                onSuccess = {
                    routeAfterAuthentication()
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            postAuthDestination = null,
                            errorMessage = exception.toUserMessage()
                        )
                    }
                }
            )
        }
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

        if (
            fullNameError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null ||
            termsError != null
        ) {

            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    termsError = termsError,
                    postAuthDestination = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeAuthMethod = AuthMethod.Email,
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = authRepository.signupWithEmailAndPassword(
                email = state.email.trim(),
                password = state.password
            )
            result.fold(
                onSuccess = {
                    routeAfterAuthentication(fullName = state.fullName)
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            postAuthDestination = null,
                            errorMessage = exception.toUserMessage()
                        )
                    }
                }
            )
        }
    }

    fun submitGoogleSignIn(idToken: String?) {
        if (idToken.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    activeAuthMethod = AuthMethod.Google,
                    postAuthDestination = null,
                    errorMessage = "Google sign-in token not found. Please try again."
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeAuthMethod = AuthMethod.Google,
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }
            val result = authRepository.signInWithGoogleIdToken(idToken)
            result.fold(
                onSuccess = {
                    routeAfterAuthentication()
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            postAuthDestination = null,
                            errorMessage = exception.toUserMessage()
                        )
                    }
                }
            )
        }
    }

    fun submitPhoneOtp() {
        val state = _uiState.value
        val verificationId = state.phoneVerificationId
        val otpError = validateOtpCode(state.otpCode)

        if (verificationId.isNullOrBlank() || otpError != null) {
            _uiState.update {
                it.copy(
                    otpCodeError = otpError ?: "Please request OTP again",
                    postAuthDestination = null,
                    errorMessage = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    activeAuthMethod = AuthMethod.Phone,
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            val result = phoneAuthRepository.verifyOtp(
                verificationId = verificationId,
                otp = state.otpCode
            )
            result.fold(
                onSuccess = {
                    resendOtpTimeJob?.cancel()
                    routeAfterAuthentication()
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            postAuthDestination = null,
                            errorMessage = exception.toUserMessage()
                        )
                    }
                }
            )
        }
    }

    fun sendPasswordResetEmail() {
        val state = _uiState.value
        val emailError = validateEmail(state.email)

        if (emailError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    errorMessage = null,
                    successMessage = null
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    successMessage = null
                )
            }

            val result = authRepository.sendPasswordResetEmail(
                email = state.email.trim()
            )

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            successMessage = " reset link sent to your email"
                        )
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.toUserMessage(),
                            successMessage = null
                        )
                    }
                }
            )
        }
    }

    private fun startOtpResendTimer() {
        resendOtpTimeJob?.cancel()
        resendOtpTimeJob = viewModelScope.launch {
            for (seconds in OTP_RESEND_SECONDS downTo 1) {
                _uiState.update {
                    it.copy(
                        resendCountdownSeconds = seconds,
                        canResendOtp = false
                    )
                }
                delay(1000L.milliseconds)
            }
            _uiState.update {
                it.copy(
                    resendCountdownSeconds = 0,
                    canResendOtp = true
                )
            }
        }
    }

    fun resendPhoneOtp(activity: Activity?) {
        val state = _uiState.value
        if (!state.canResendOtp) return
        if (activity == null) {
            _uiState.update {
                it.copy(errorMessage = "Unable to resend OTP. Please reopen the app and try again.")
            }
            return
        }
        val formattedPhoneNumber =
            state.countryCode + state.phoneNumber.filter(Char::isDigit).takeLast(10)
        _uiState.update {
            it.copy(
                activeAuthMethod = AuthMethod.Phone,
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )
        }
        sendPhoneOtp(
            activity = activity,
            phoneNumber = formattedPhoneNumber,
            resendToken = state.phoneResendToken,
            onOtpSent = { _, _ -> }
        )
    }

    private fun sendPhoneOtp(
        activity: Activity,
        phoneNumber: String,
        resendToken: Any?,
        onOtpSent: (verificationId: String, phoneNumber: String) -> Unit
    ) {
        phoneAuthRepository.sendOtp(
            activity = activity,
            phoneNumber = phoneNumber,
            resendToken = resendToken,
            callbacks = object : PhoneAuthCallbacks {
                override fun onCodeSent(verificationId: String, resendToken: Any?) {
                    _uiState.update {
                        it.copy(
                            phoneVerificationId = verificationId,
                            phoneResendToken = resendToken,
                            phoneNumber = phoneNumber.filter(Char::isDigit).takeLast(10),
                            activeAuthMethod = AuthMethod.Phone,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "OTP sent successfully"

                        )
                    }
                    startOtpResendTimer()
                    onOtpSent(verificationId, phoneNumber)
                }

                override fun onVerificationCompleted(otpCode: String?) {
                    _uiState.update {
                        it.copy(
                            otpCode = otpCode.orEmpty(),
                            activeAuthMethod = AuthMethod.Phone,
                            isLoading = false,
                            errorMessage = null,
                            successMessage = "OTP detected automatically"
                        )
                    }
                }

                override fun onVerificationFailed(message: String) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            postAuthDestination = null,
                            errorMessage = message,
                            successMessage = null
                        )
                    }
                }
            }
        )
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


    fun resetAuthState() {
        _uiState.update {
            it.copy(
                isLoading = false,
                postAuthDestination = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    private suspend fun routeAfterAuthentication(fullName: String? = null) {
        val userId = authRepository.currentUserId
        if (userId.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    postAuthDestination = null,
                    errorMessage = "User session not found. Please login again."
                )
            }
            return
        }

        userAccountRepository.syncCurrentUser(fullName).fold(
            onSuccess = {
                val destination = isProfileCompletedUseCase(userId)
                    .getOrDefault(false)
                    .toAuthDestination()

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        postAuthDestination = destination,
                        errorMessage = null
                    )
                }
            },
            onFailure = { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        postAuthDestination = null,
                        errorMessage = exception.toUserMessage()
                    )
                }
            }
        )
    }
    private fun validatePhoneNumber(value: String): String? {
        val digits = value.filter(Char::isDigit)
        return when {
            digits.isEmpty() -> "Phone number is required"
            digits.length != 10 -> "Enter a valid 10 digit phone number"
            else -> null
        }
    }

    private fun validateOtpCode(value: String): String? {
        return when {
            value.trim().isEmpty() -> "OTP is required"
            value.trim().length < 6 -> "Enter a valid 6 digit OTP"
            else -> null
        }
    }

    private fun Boolean.toAuthDestination(): AuthDestination {
        return if (this) {
            AuthDestination.Dashboard
        } else {
            AuthDestination.ProfileSetup
        }
    }

    private fun Throwable.toUserMessage(): String {
        return when ((this as? FirebaseAuthException)?.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Enter a valid email address"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "This email is already registered"
            "ERROR_WEAK_PASSWORD" -> "Password is too weak"
            "ERROR_USER_NOT_FOUND" -> "No account found with this email"
            "ERROR_WRONG_PASSWORD" -> "Incorrect password"
            "ERROR_INVALID_CREDENTIAL" -> "Invalid email or password"
            "ERROR_NETWORK_REQUEST_FAILED" -> "Please check your internet connection"
            "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> "An account already exists with another sign-in method"
            "ERROR_INVALID_VERIFICATION_CODE" -> "Invalid OTP. Please check and try again"
            "ERROR_SESSION_EXPIRED" -> "OTP expired. Please request a new code"
            "ERROR_TOO_MANY_REQUESTS" -> "Too many attempts. Please try again later"
            else -> localizedMessage ?: "Authentication failed. Please try again"
        }
    }



    override fun onCleared() {
        resendOtpTimeJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val OTP_RESEND_SECONDS = 30
    }
}