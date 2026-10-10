package com.example.preppilot.domain.usecase.practice

import com.example.preppilot.domain.model.practice.AiPracticeTopicBundle
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.user.UserProfile
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.practice.AiPracticeTopicCacheRepository
import com.example.preppilot.domain.repository.practice.AiPracticeTopicGenerationRepository
import com.example.preppilot.domain.usecase.profile.GetProfileUseCase
import javax.inject.Inject

class GetAiPracticeTopicsUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val getProfile: GetProfileUseCase,
    private val topicCacheRepository: AiPracticeTopicCacheRepository,
    private val topicGenerationRepository: AiPracticeTopicGenerationRepository
) {

    suspend operator fun invoke(
        recommendation: PracticeCategory
    ): Result<AiPracticeTopicBundle> = runCatching {
        require(recommendation.id.isNotBlank()) {
            "Recommendation ID is required."
        }

        val userId = authRepository.currentUserId
            ?: throw IllegalStateException("User session not found. Please login again.")

        val profile = getProfile(userId).getOrThrow()
            ?: throw IllegalStateException("Complete your profile before starting practice.")

        val profileSignature = profile.toPracticeProfileSignature()

        topicCacheRepository.getTopicBundle(
            userId = userId,
            recommendationId = recommendation.id,
            profileSignature = profileSignature
        ).getOrThrow()?.let { cachedBundle ->
            return@runCatching cachedBundle
        }

        val generatedTopics = topicGenerationRepository.generateTopics(
            recommendation = recommendation,
            profile = profile
        ).getOrThrow()

        val generatedBundle = AiPracticeTopicBundle(
            userId = userId,
            recommendationId = recommendation.id,
            recommendationTitle = recommendation.title,
            recommendationDescription = recommendation.description,
            recommendationReason = recommendation.recommendationReason,
            priority = recommendation.priority,
            profileSignature = profileSignature,
            topics = generatedTopics
        )

        topicCacheRepository.saveTopicBundle(generatedBundle).getOrThrow()

        generatedBundle
    }

    private fun UserProfile.toPracticeProfileSignature(): String {
        return listOf(
            updatedAt.toString(),
            targetRole.normalized(),
            preferredDomain.normalized(),
            technicalSkills.normalizedList(),
            softSkills.normalizedList(),
            customSkills.normalizedList()
        ).joinToString(separator = "|")
    }

    private fun List<String>.normalizedList(): String {
        return map { skill -> skill.normalized() }
            .filter { skill -> skill.isNotBlank() }
            .sorted()
            .joinToString(separator = ",")
    }

    private fun String.normalized(): String {
        return trim()
            .lowercase()
            .replace(Regex("\\s+"), " ")
    }
}