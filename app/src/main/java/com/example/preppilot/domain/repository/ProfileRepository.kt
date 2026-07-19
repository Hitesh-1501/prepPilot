package com.example.preppilot.domain.repository

import com.example.preppilot.domain.model.UserProfile

interface ProfileRepository {
    suspend fun saveProfile(profile: UserProfile): Result<Unit>
    suspend fun getProfile(userId: String): Result<UserProfile?>
    suspend fun isProfileCompleted(userId: String): Result<Boolean>
}