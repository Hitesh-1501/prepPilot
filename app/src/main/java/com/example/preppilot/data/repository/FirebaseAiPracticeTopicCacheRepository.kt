package com.example.preppilot.data.repository

import com.example.preppilot.domain.model.practice.AiPracticeTopic
import com.example.preppilot.domain.model.practice.AiPracticeTopicBundle
import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.repository.practice.AiPracticeTopicCacheRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAiPracticeTopicCacheRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) : AiPracticeTopicCacheRepository {
    override suspend fun getTopicBundle(
        userId: String,
        recommendationId: String,
        profileSignature: String
    ): Result<AiPracticeTopicBundle?> = runCatching {
        val document = topicBundleDocument(
            userId = userId,
            recommendationId = recommendationId
        ).get().await()

        if (
            !document.exists() ||
            document.getBoolean(REFRESH_REQUIRED_FIELD) == true ||
            document.getString(PROFILE_SIGNATURE_FIELD) != profileSignature
        ) {
            return@runCatching null
        }

        document.toAiPracticeTopicBundleOrNull()
    }

    override suspend fun saveTopicBundle(bundle: AiPracticeTopicBundle): Result<Unit> = runCatching {
        require(bundle.userId.isNotBlank()) {
            "User session not found."
        }
        require(bundle.recommendationId.isNotBlank()) {
            "Recommendation ID is required."
        }
        require(bundle.topics.isNotEmpty()) {
            "At least one generated topic is required."
        }

        val currentTime = System.currentTimeMillis()

        val bundleToSave = bundle.copy(
            generatedAt = bundle.generatedAt.takeIf { it > 0L } ?: currentTime,
            updatedAt = currentTime,
            refreshRequired = false
        )
        topicBundleDocument(
            userId = bundleToSave.userId,
            recommendationId = bundleToSave.recommendationId
        )
            .set(bundleToSave.toFirestoreMap(), SetOptions.merge())
            .await()
    }

    override suspend fun invalidateTopicBundle(
        userId: String,
        recommendationId: String
    ): Result<Unit> = runCatching {
        topicBundleDocument(
            userId = userId,
            recommendationId = recommendationId
        )
            .set(
                mapOf(REFRESH_REQUIRED_FIELD to true),
                SetOptions.merge()
            )
            .await()
    }

    private fun topicBundleDocument(
        userId: String,
        recommendationId: String
    ) = firestore
        .collection(USERS_COLLECTION)
        .document(userId)
        .collection(PRACTICE_TOPICS_SUBCOLLECTION)
        .document(recommendationId)

    private fun AiPracticeTopicBundle.toFirestoreMap(): Map<String, Any> {
        return mapOf(
            "userId" to userId,
            "recommendationId" to recommendationId,
            "recommendationTitle" to recommendationTitle,
            "recommendationDescription" to recommendationDescription,
            "recommendationReason" to recommendationReason,
            "priority" to priority.name,
            PROFILE_SIGNATURE_FIELD to profileSignature,
            "topics" to topics.map { it.toFirestoreMap() },
            "generatedAt" to generatedAt,
            "updatedAt" to updatedAt,
            REFRESH_REQUIRED_FIELD to refreshRequired
        )
    }


    private fun AiPracticeTopic.toFirestoreMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "title" to title,
            "description" to description,
            "difficulty" to difficulty.name,
            "questionCount" to questionCount,
            "completedQuestionCount" to completedQuestionCount,
            "accuracyPercent" to accuracyPercent,
            "estimatedMinutes" to estimatedMinutes,
            "isCompleted" to isCompleted
        )
    }

    private fun DocumentSnapshot.toAiPracticeTopicBundleOrNull(): AiPracticeTopicBundle? {
        if (!exists()) return null

        return AiPracticeTopicBundle(
            userId = getString("userId").orEmpty(),
            recommendationId = getString("recommendationId").orEmpty(),
            recommendationTitle = getString("recommendationTitle").orEmpty(),
            recommendationDescription = getString("recommendationDescription").orEmpty(),
            recommendationReason = getString("recommendationReason").orEmpty(),
            priority = getString("priority").toPracticePriority(),
            profileSignature = getString(PROFILE_SIGNATURE_FIELD).orEmpty(),
            topics = get("topics").toAiPracticeTopics(),
            generatedAt = getLong("generatedAt") ?: 0L,
            updatedAt = getLong("updatedAt") ?: 0L,
            refreshRequired = getBoolean(REFRESH_REQUIRED_FIELD) ?: false
        )
    }



    private fun Any?.toAiPracticeTopics(): List<AiPracticeTopic> {
        return (this as? List<*>)
            ?.mapNotNull { it as? Map<*, *> }
            ?.mapNotNull { item ->
                val id = item["id"] as? String ?: return@mapNotNull null
                val title = item["title"] as? String ?: return@mapNotNull null

                AiPracticeTopic(
                    id = id,
                    title = title,
                    description = item["description"] as? String ?: "",
                    difficulty = (item["difficulty"] as? String).toPracticeDifficulty(),
                    questionCount = (item["questionCount"] as? Number)?.toInt() ?: 0,
                    completedQuestionCount = (
                            item["completedQuestionCount"] as? Number
                            )?.toInt() ?: 0,
                    accuracyPercent = (item["accuracyPercent"] as? Number)?.toInt() ?: 0,
                    estimatedMinutes = (item["estimatedMinutes"] as? Number)?.toInt() ?: 0,
                    isCompleted = item["isCompleted"] as? Boolean ?: false
                )
            }
            .orEmpty()
    }
    private fun String?.toPracticePriority(): PracticePriority {
        return when (this) {
            PracticePriority.High.name -> PracticePriority.High
            PracticePriority.Low.name -> PracticePriority.Low
            else -> PracticePriority.Medium
        }
    }

    private fun String?.toPracticeDifficulty(): PracticeDifficulty {
        return when (this) {
            PracticeDifficulty.Intermediate.name -> PracticeDifficulty.Intermediate
            PracticeDifficulty.Advanced.name -> PracticeDifficulty.Advanced
            else -> PracticeDifficulty.Beginner
        }
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val PRACTICE_TOPICS_SUBCOLLECTION = "practiceTopics"

        const val PROFILE_SIGNATURE_FIELD = "profileSignature"
        const val REFRESH_REQUIRED_FIELD = "refreshRequired"
    }
}