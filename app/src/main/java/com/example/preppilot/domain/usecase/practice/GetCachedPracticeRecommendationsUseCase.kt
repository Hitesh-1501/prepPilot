package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class GetCachedPracticeRecommendationsUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val practiceRepository: PracticeRepository
) {
    suspend operator fun invoke(): Result<List<PracticeCategory>?> {
        val userId = authRepository.currentUserId
            ?: return Result.failure(
                IllegalArgumentException("User session not found")
            )

        return practiceRepository.getCachedRecommendedCategories(userId)
    }
}


