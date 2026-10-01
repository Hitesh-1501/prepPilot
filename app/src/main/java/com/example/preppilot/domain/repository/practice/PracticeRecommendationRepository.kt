package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticeRecommendationRanking
import com.example.preppilot.domain.model.user.UserProfile

interface PracticeRecommendationRepository {
    suspend fun rankRecommendations(
        profile: UserProfile,
        allowedCategories: List<PracticeCategory>,
        maxRecommendations: Int
    ): Result<List<PracticeRecommendationRanking>>
}