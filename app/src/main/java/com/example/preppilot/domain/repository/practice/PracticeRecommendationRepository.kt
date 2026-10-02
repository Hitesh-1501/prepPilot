package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.PracticeRecommendationRanking
import com.example.preppilot.domain.model.user.UserProfile

interface PracticeRecommendationRepository {
    suspend fun generateRecommendations(
        profile: UserProfile,
        excludedExploreTopics: List<String>,
        maxRecommendations: Int
    ): Result<List<PracticeRecommendationRanking>>
}