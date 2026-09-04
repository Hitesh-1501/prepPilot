package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeSession
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class StartPracticeSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(
        categoryId: String,
        topicId: String
    ): Result<PracticeSession> {
        val userId = authRepository.currentUserId
            ?: return Result.failure(IllegalStateException("User session not found"))

        if (categoryId.isBlank()) {
            return Result.failure(IllegalArgumentException("Category id is required"))
        }

        if (topicId.isBlank()) {
            return Result.failure(IllegalArgumentException("Topic id is required"))
        }

        return practiceRepository.startPracticeSession(
            userId = userId,
            categoryId = categoryId,
            topicId = topicId
        )
    }
}