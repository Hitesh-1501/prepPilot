package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.AiPracticeTopic
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.user.UserProfile

interface AiPracticeTopicGenerationRepository {
    suspend fun generateTopics(
        recommendation: PracticeCategory,
        profile: UserProfile
    ): Result<List<AiPracticeTopic>>
}