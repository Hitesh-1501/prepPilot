package com.example.preppilot.data.repository
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.repository.practice.PracticeRecommendationCacheRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

class FirebasePracticeRecommendationCacheRepository @Inject constructor(
    private val firestore: FirebaseFirestore
): PracticeRecommendationCacheRepository {

    private val memoryCache = ConcurrentHashMap<String, CachedRecommendations>()

    override suspend fun getRecommendations(
        userId: String,
        profileSignature: String
    ): Result<List<PracticeCategory>?> = runCatching {
        memoryCache[userId]
            ?.takeIf { it.profileSignature == profileSignature }
            ?.let { cached ->
                return@runCatching cached.recommendations
            }
        val document = recommendationDocument(userId).get().await()

        if (
            !document.exists() ||
            document.getBoolean(REFRESH_REQUIRED_FIELD) == true ||
            document.getString(PROFILE_SIGNATURE_FIELD) != profileSignature
        ) {
            return@runCatching null
        }
        val recommendations = document.toPracticeRecommendations()
        if (recommendations.isNotEmpty()) {
            memoryCache[userId] = CachedRecommendations(
                profileSignature = profileSignature,
                recommendations = recommendations
            )
        }
        recommendations.takeIf { it.isNotEmpty() }
    }

    override suspend fun saveRecommendations(
        userId: String,
        profileSignature: String,
        recommendations: List<PracticeCategory>
    ): Result<Unit> = runCatching {

        val savedAt = System.currentTimeMillis()

        recommendationDocument(userId)
            .set(
                mapOf(
                    PROFILE_SIGNATURE_FIELD to profileSignature,
                    REFRESH_REQUIRED_FIELD to false,
                    GENERATED_AT_FIELD to savedAt,
                    RECOMMENDATIONS_FIELD to recommendations.map { item ->
                        mapOf(
                            "id" to item.id,
                            "title" to item.title,
                            "description" to item.description,
                            "priority" to item.priority.name,
                            "progressPercent" to item.progressPercent,
                            "recommendationReason" to item.recommendationReason
                        )
                    }
                ),
                SetOptions.merge()
            )
            .await()

        memoryCache[userId] = CachedRecommendations(
            profileSignature = profileSignature,
            recommendations = recommendations
        )
    }

    override suspend fun invalidateRecommendations(userId: String): Result<Unit> = runCatching {
        recommendationDocument(userId)
            .set(
                mapOf(REFRESH_REQUIRED_FIELD to true),
                SetOptions.merge()
            )
            .await()

        memoryCache.remove(userId)
    }

    private fun recommendationDocument(userId: String) =
        firestore
            .collection(USERS_COLLECTION)
            .document(userId)
            .collection(PRACTICE_SUBCOLLECTION)
            .document(RECOMMENDATIONS_DOCUMENT)

    private fun DocumentSnapshot.toPracticeRecommendations(): List<PracticeCategory> {
        return (get(RECOMMENDATIONS_FIELD) as? List<*>)
            ?.mapNotNull { it as? Map<*, *> }
            ?.mapNotNull { item ->
                val title = item["title"] as? String ?: return@mapNotNull null

                PracticeCategory(
                    id = item["id"] as? String ?: "",
                    title = title,
                    description = item["description"] as? String ?: "",
                    priority = (item["priority"] as? String).toPracticePriority(),
                    progressPercent = (item["progressPercent"] as? Long)?.toInt() ?: 0,
                    isAiRecommendation = true,
                    recommendationReason = item["recommendationReason"] as? String ?: ""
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

    private data class CachedRecommendations(
        val profileSignature: String,
        val recommendations: List<PracticeCategory>
    )

    private companion object {
        const val USERS_COLLECTION = "users"
        const val PRACTICE_SUBCOLLECTION = "practice"
        const val RECOMMENDATIONS_DOCUMENT = "recommendations"

        const val PROFILE_SIGNATURE_FIELD = "profileSignature"
        const val REFRESH_REQUIRED_FIELD = "refreshRequired"
        const val GENERATED_AT_FIELD = "generatedAt"
        const val RECOMMENDATIONS_FIELD = "recommendations"
    }

}