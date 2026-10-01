package com.example.preppilot.data.gemini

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

    override suspend fun rankRecommendations(
        profile: UserProfile,
        allowedCategories: List<PracticeCategory>,
        maxRecommendations: Int
    ): Result<List<PracticeRecommendationRanking>> = runCatching {
        require(allowedCategories.isNotEmpty()) {
            "No practice categories are available."
        }

        val response = generativeModel.generateContent(
            GeminiPracticeRecommendationPrompt.build(
                profile = profile,
                allowedCategories = allowedCategories,
                maxRecommendations = maxRecommendations
            )
        )

        parseRecommendations(
            responseText = response.text.orEmpty(),
            allowedCategories = allowedCategories,
            maxRecommendations = maxRecommendations
        )
    }

    private fun parseRecommendations(
        responseText : String,
        allowedCategories: List<PracticeCategory>,
        maxRecommendations: Int
    ): List<PracticeRecommendationRanking> {
        val allowedIds = allowedCategories.map { it.id }.toSet()
        val json = JSONObject(responseText.extractJsonObject())
        val recommendations = json.optJSONArray("recommendations")

        return recommendations.toRankings()
            .filter { it.categoryId in allowedIds }
            .distinctBy { it.categoryId }
            .take(maxRecommendations.coerceAtLeast(1))
    }

    private fun JSONArray?.toRankings() : List<PracticeRecommendationRanking> {
        if (this == null) return emptyList()

        return List(length()) { index -> optJSONObject(index)}
            .mapNotNull { item ->
                item?.let {
                    val categoryId = it.optString("categoryId").trim()
                    if (categoryId.isBlank()) {
                        null
                    } else {
                        PracticeRecommendationRanking(
                            categoryId = categoryId,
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
}