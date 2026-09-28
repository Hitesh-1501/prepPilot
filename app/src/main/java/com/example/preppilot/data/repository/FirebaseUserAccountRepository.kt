package com.example.preppilot.data.repository

import com.example.preppilot.domain.repository.user.UserAccountRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseUserAccountRepository @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
): UserAccountRepository{
    override suspend fun syncCurrentUser(fullName: String?): Result<Unit> {
        return try {
            val firebaseUser = firebaseAuth.currentUser
                ?: return Result.failure(
                    IllegalStateException("User session not found. Please login again.")
                )
            val userDocument = firestore
                .collection(USERS_COLLECTION)
                .document(firebaseUser.uid)
            val existingDocument = userDocument.get().await()
            val existingName = existingDocument.getString(FULL_NAME_FIELD)
                ?.trim()
                ?.takeIf { it.isNotBlank() }

            val resolvedName = fullName
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: firebaseUser.displayName
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
                ?: existingName
                ?: ""

            val currentTime = System.currentTimeMillis()

            val userData = mutableMapOf<String, Any?>(
                "userId" to firebaseUser.uid,
                FULL_NAME_FIELD to resolvedName,
                "email" to firebaseUser.email,
                "phoneNumber" to firebaseUser.phoneNumber,
                "photoUrl" to firebaseUser.photoUrl?.toString(),
                "authProviders" to firebaseUser.providerData
                    .map { it.providerId }
                    .filterNot { it == "firebase" },
                "updatedAt" to currentTime
            )
            if (!existingDocument.exists()) {
                userData["createdAt"] = currentTime
            }

            userDocument.set(userData, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
    private companion object {
        const val USERS_COLLECTION = "users"
        const val FULL_NAME_FIELD = "fullName"
    }
}

