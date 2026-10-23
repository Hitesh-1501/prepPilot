package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.model.practice.PracticeTopic
import com.example.preppilot.domain.model.user.UserProfile

interface PracticeQuestionGenerationRepository {
    suspend fun  generateQuestions(
        topic: PracticeTopic,
        profile: UserProfile
    ): Result<List<PracticeQuestion>>
}