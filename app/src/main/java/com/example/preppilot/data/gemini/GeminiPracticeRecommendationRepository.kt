package com.example.preppilot.data.gemini

import android.util.Log
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.model.practice.PracticeRecommendationRanking
import com.example.preppilot.domain.model.user.UserProfile
import com.example.preppilot.domain.repository.practice.PracticeRecommendationRepository
import com.google.firebase.ai.GenerativeModel
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
class GeminiPracticeRecommendationRepository @Inject constructor(
    private val generativeModel: GenerativeModel
): PracticeRecommendationRepository {


    override suspend fun generateRecommendations(
        profile: UserProfile,
        excludedExploreTopics: List<String>,
        maxRecommendations: Int
    ): Result<List<PracticeRecommendationRanking>> = runCatching {
        val response = generativeModel.generateContent(
            GeminiPracticeRecommendationPrompt.build(
                profile = profile,
                excludedExploreTopics = excludedExploreTopics,
                maxRecommendations = maxRecommendations
            )
        )
        val responseText = response.text.orEmpty()

        Log.d(TAG, "Gemini response: $responseText")

        parseRecommendations(
            responseText = responseText,
            excludedExploreTopics = excludedExploreTopics,
            maxRecommendations = maxRecommendations
        )
    }

    private fun parseRecommendations(
        responseText : String,
        excludedExploreTopics: List<String>,
        maxRecommendations: Int
    ): List<PracticeRecommendationRanking> {

        val json = JSONObject(responseText.extractJsonObject())
        val recommendations = json.optJSONArray("recommendations")

        val parsedRecommendations = recommendations.toRankings()
            .filterNot { recommendation ->
                recommendation.title.matchesExcludedTopic(excludedExploreTopics)
            }
            .distinctBy { it.title.normalizeTopic() }
            .take(maxRecommendations.coerceAtLeast(1))

        require(parsedRecommendations.isNotEmpty()) {
            "Gemini did not return usable practice recommendations."
        }

        return parsedRecommendations
    }

    private fun JSONArray?.toRankings() : List<PracticeRecommendationRanking> {
        if (this == null) return emptyList()

        return List(length()) { index -> optJSONObject(index)}
            .mapNotNull { item ->
                item?.let {
                    val title = it.optString("title").trim()
                    val description = it.optString("description").trim()

                    if (title.isBlank() || description.isBlank()) {
                        null
                    } else {
                        PracticeRecommendationRanking(
                            id = it.optString("id")
                                .toSafeId()
                                .ifBlank { title.toSafeId() },
                            title = title,
                            description = description,
                            priority = it.optString("priority").toPracticePriority(),
                            reason = it.optString("reason")
                                .replace("\n", " ")
                                .trim()
                                .take(160)
                        )
                    }
                }
            }
    }

    private fun String.toPracticePriority(): PracticePriority {
        return when (trim().lowercase()) {
            "high" -> PracticePriority.High
            "low" -> PracticePriority.Low
            else -> PracticePriority.Medium
        }
    }

    private fun String.extractJsonObject(): String {
        val cleaned = replace("```json", "")
            .replace("```", "")
            .trim()
        val startIndex = cleaned.indexOf('{')
        val endIndex = cleaned.lastIndexOf('}')

        require(startIndex in 0..<endIndex) {
            "Gemini response did not contain valid recommendation JSON."
        }

        return cleaned.substring(startIndex, endIndex + 1)
    }

    private fun String.matchesExcludedTopic(excludedTopics: List<String>): Boolean {
        val normalizedTitle = normalizeTopic()
        return  excludedTopics.any { topic ->
            val normalizedTopic = topic.normalizeTopic()
            normalizedTitle == normalizedTopic ||
                    normalizedTitle.contains(normalizedTopic) ||
                    normalizedTopic.contains(normalizedTitle)
        }
    }

    private fun String.normalizeTopic(): String {
        return lowercase()
            .replace(Regex("[^a-z0-9]"), "")
            .trim()
    }

    private fun String.toSafeId(): String {
        return lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(60)
    }

    private companion object {
        private const val TAG = "PracticeRecommendations"
    }
}