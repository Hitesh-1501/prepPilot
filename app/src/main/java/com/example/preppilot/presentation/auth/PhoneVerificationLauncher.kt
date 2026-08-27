package com.example.preppilot.presentation.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import java.util.concurrent.TimeUnit

@Composable
fun rememberPhoneVerificationLauncher(
    onCodeSent: (verificationId: String) -> Unit,
    onVerificationFailed: (String) -> Unit,
    onAutoCodeRetrieved: (String) -> Unit = {}
): (String) -> Unit{

    val context = LocalContext.current
    val activity = remember(context){  context.findActivity() }

    return remember(activity,onCodeSent,onVerificationFailed,onAutoCodeRetrieved){
        phoneLauncher@{ phoneNumber ->
            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks(){
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    credential.smsCode?.let(onAutoCodeRetrieved)
                }

                override fun onVerificationFailed(exception: FirebaseException) {
                    onVerificationFailed(
                        exception.localizedMessage
                            ?: "Unable to send OTP. Please check your phone number and try again."
                    )
                }
                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    onCodeSent(verificationId)
                }
            }
            val currentActivity = activity
            if (currentActivity == null) {
                onVerificationFailed("Activity not found. Please reopen the app and try again.")
                return@phoneLauncher
            }
            val options = PhoneAuthOptions.newBuilder(FirebaseAuth.getInstance())
                .setPhoneNumber(phoneNumber)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(currentActivity)
                .setCallbacks(callbacks)
                .build()

            PhoneAuthProvider.verifyPhoneNumber(options)

        }
    }
}


private tailrec  fun Context.findActivity(): Activity? {
    return when(this) {
        is Activity -> this
        is ContextWrapper -> this.baseContext.findActivity()
        else -> null
    }
}