package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.PracticeResult
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.practice.AiPracticeTopicCacheRepository
import com.example.preppilot.domain.repository.practice.PracticeRepository
import javax.inject.Inject

class CompletePracticeSessionUseCase @Inject constructor(
    private val practiceRepository: PracticeRepository,
    private val authRepository: AuthRepository,
    private val topicCacheRepository: AiPracticeTopicCacheRepository
) {
    suspend operator fun invoke(sessionId: String): Result<PracticeResult> = runCatching {
        require(sessionId.isNotBlank()) {
            "Practice session id is required."
        }
        val session = practiceRepository
            .getPracticeSession(sessionId)
            .getOrThrow()
        val result = practiceRepository
            .completePracticeSession(sessionId)
            .getOrThrow()
        val isFullSession = result.totalQuestions > 0 &&
                result.completedQuestions >= result.totalQuestions

        val performanceNeedsRefresh = result.overallScore < 60 ||
                result.weakTopics.size >= 2

        if (
            session != null &&
            session.categoryId.isNotBlank() &&
            (isFullSession || performanceNeedsRefresh)
        ) {
            val userId = authRepository.currentUserId
            if (!userId.isNullOrBlank()) {
                topicCacheRepository
                    .invalidateTopicBundle(
                        userId = userId,
                        recommendationId = session.categoryId
                    )
                    .onFailure {

                    }
            }
        }
        result
    }
}