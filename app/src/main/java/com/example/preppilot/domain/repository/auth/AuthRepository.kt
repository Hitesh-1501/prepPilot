package com.example.preppilot.domain.repository.auth

interface AuthRepository {
    val currentUserId: String?

    fun isUserLoggedIn(): Boolean

    suspend fun loginWithEmailAndPassword(
        email: String,
        password: String
    ): Result<Unit>

    suspend fun signupWithEmailAndPassword(
        email: String,
        password: String
    ): Result<Unit>

    suspend fun sendPasswordResetEmail(
        email: String
    ): Result<Unit>

    suspend fun signInWithGoogleIdToken(
        idToken: String
    ): Result<Unit>

    suspend fun signWithPhoneOtp(
        verificationId: String,
        otp: String
    ): Result<Unit>

    fun logout()

}