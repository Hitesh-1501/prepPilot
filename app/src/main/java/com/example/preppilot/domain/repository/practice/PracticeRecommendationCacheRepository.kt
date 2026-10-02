package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.PracticeCategory

interface PracticeRecommendationCacheRepository {
    suspend fun getRecommendations(
        userId: String,
        profileSignature: String
    ): Result<List<PracticeCategory>?>

    suspend fun  saveRecommendations(
        userId: String,
        profileSignature: String,
        recommendations: List<PracticeCategory>
    ): Result<Unit>

    suspend fun invalidateRecommendations(userId: String): Result<Unit>
}