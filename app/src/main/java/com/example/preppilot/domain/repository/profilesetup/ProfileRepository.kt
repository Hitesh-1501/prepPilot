package com.example.preppilot.domain.repository.profilesetup

import com.example.preppilot.domain.model.user.UserProfile

interface ProfileRepository {
    suspend fun saveProfile(profile: UserProfile): Result<Unit>
    suspend fun getProfile(userId: String): Result<UserProfile?>
    suspend fun isProfileCompleted(userId: String): Result<Boolean>
}