package com.example.preppilot.data.repository

import com.example.preppilot.domain.repository.auth.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
): AuthRepository {

    override val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    override fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    override suspend fun loginWithEmailAndPassword(email: String, password: String): Result<Unit> {
        return try {
            firebaseAuth
                .signInWithEmailAndPassword(email.trim(),password)
                .await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun signupWithEmailAndPassword(email: String, password: String): Result<Unit> {
        return try {
            firebaseAuth
                .createUserWithEmailAndPassword(email.trim(),password)
                .await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            firebaseAuth
                .sendPasswordResetEmail(email.trim())
                .await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<Unit> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken,null)
            firebaseAuth
                .signInWithCredential(credential)
                .await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun signWithPhoneOtp(
        verificationId: String,
        otp: String
    ): Result<Unit> {
        return try {
            val credential = PhoneAuthProvider.getCredential(
                verificationId.trim(),
                otp.trim()
            )
            firebaseAuth
                .signInWithCredential(credential)
                .await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override fun logout() {
        firebaseAuth.signOut()
    }
}