package com.example.preppilot.domain.repository.auth

import android.app.Activity

interface PhoneAuthRepository {
    fun sendOtp(
        activity: Activity,
        phoneNumber: String,
        resendToken: Any? = null,
        callbacks: PhoneAuthCallbacks
    )

    suspend fun verifyOtp(
        verificationId: String,
        otp: String
    ): Result<Unit>
}

interface PhoneAuthCallbacks {
    fun onCodeSent(verificationId: String, resendToken: Any?)
    fun onVerificationCompleted(otpCode: String?)
    fun onVerificationFailed(message: String)
}