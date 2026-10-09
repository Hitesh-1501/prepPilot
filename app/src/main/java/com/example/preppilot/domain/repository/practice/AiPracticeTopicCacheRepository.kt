package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.AiPracticeTopicBundle

interface AiPracticeTopicCacheRepository {
    suspend fun getTopicBundle(
        userId: String,
        recommendationId: String,
        profileSignature: String
    ): Result<AiPracticeTopicBundle?>

    suspend fun saveTopicBundle(
        bundle: AiPracticeTopicBundle
    ): Result<Unit>

    suspend fun invalidateTopicBundle(
        userId: String,
        recommendationId: String
    ): Result<Unit>

}