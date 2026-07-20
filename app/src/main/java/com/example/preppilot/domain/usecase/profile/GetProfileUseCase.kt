package com.example.preppilot.domain.usecase.profile

import com.example.preppilot.domain.model.UserProfile
import com.example.preppilot.domain.repository.ProfileRepository
import com.google.firebase.firestore.auth.User
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(userId: String): Result<UserProfile?> {
        val cleanUserId = userId.trim()
        if(cleanUserId.isBlank()) {
            return Result.failure(
                IllegalArgumentException("User session not found. Please login again.")
            )
        }
        return profileRepository.getProfile(cleanUserId)
    }
}