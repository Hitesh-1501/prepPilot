package com.example.preppilot.data.repository

import android.app.Activity
import com.example.preppilot.domain.repository.auth.PhoneAuthCallbacks
import com.example.preppilot.domain.repository.auth.PhoneAuthRepository
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class FirebasePhoneAuthRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth
): PhoneAuthRepository {
    override fun sendOtp(
        activity: Activity,
        phoneNumber: String,
        resendToken: Any?,
        callbacks: PhoneAuthCallbacks
    ) {
        val firebaseCallbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                callbacks.onVerificationCompleted(credential.smsCode)
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                callbacks.onVerificationFailed(
                    exception.localizedMessage
                        ?: "Unable to send OTP. Please try again."
                )
            }

            override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                callbacks.onCodeSent(
                    verificationId =  verificationId,
                    resendToken = token
                )
            }
        }
        val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(phoneNumber.trim())
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(firebaseCallbacks)

        (resendToken as? PhoneAuthProvider.ForceResendingToken)?.let { token ->
            optionsBuilder.setForceResendingToken(token)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    override suspend fun verifyOtp(
        verificationId: String,
        otp: String
    ): Result<Unit> {
        return try {
            val credential = PhoneAuthProvider.getCredential(
                verificationId.trim(),
                otp.trim()
            )

            firebaseAuth.signInWithCredential(credential).await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}