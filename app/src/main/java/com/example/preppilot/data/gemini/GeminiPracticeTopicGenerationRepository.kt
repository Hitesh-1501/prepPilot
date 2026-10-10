package com.example.preppilot.data.gemini

import com.example.preppilot.domain.model.practice.AiPracticeTopic
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.model.user.UserProfile
import com.example.preppilot.domain.repository.practice.AiPracticeTopicGenerationRepository
import com.google.firebase.ai.GenerativeModel
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class GeminiPracticeTopicGenerationRepository @Inject constructor(
    private val generativeModel: GenerativeModel
) : AiPracticeTopicGenerationRepository {

    override suspend fun generateTopics(
        recommendation: PracticeCategory,
        profile: UserProfile
    ): Result<List<AiPracticeTopic>> = runCatching {
            val response = generativeModel.generateContent(
                prompt = GeminiPracticeTopicGenerationPrompt.build(
                    recommendation = recommendation,
                    profile = profile
                )
            )
            parseTopics(
                responseText = response.text.orEmpty(),
                priority = recommendation.priority
            )
    }

    private fun parseTopics(
        responseText: String,
        priority: PracticePriority
    ): List<AiPracticeTopic> {
        val expectedRange = priority.topicCountRange()
        val json = JSONObject(responseText.extractJsonObject())
        val parsedTopics = json.optJSONArray("topics")
            .toTopics()
            .distinctBy { topic -> topic.title.normalizeTopic() }
            .take(expectedRange.last)

        require(parsedTopics.size >= expectedRange.first) {
            "Gemini returned ${parsedTopics.size} topics. " +
                    "At least ${expectedRange.first} topics are required."
        }

        require(parsedTopics.map { it.difficulty }.distinct().size == 3) {
            "Gemini must return Beginner, Intermediate, and Advanced topics."
        }

        return parsedTopics
    }

    private fun JSONArray?.toTopics(): List<AiPracticeTopic> {
        if (this == null) return emptyList()
        return List(length()) { index -> optJSONObject(index) }
            .mapNotNull { item ->
                item?.let { topicJson ->
                    val title = topicJson.optString("title").trim()
                    val description = topicJson.optString("description").trim()

                    if (title.isBlank() || description.isBlank()) {
                        null
                    } else {
                        AiPracticeTopic(
                            id = title.toSafeId(),
                            title = title,
                            description = description,
                            difficulty = topicJson
                                .optString("difficulty")
                                .toPracticeDifficulty(),
                            questionCount = topicJson
                                .optInt("questionCount", DEFAULT_QUESTION_COUNT)
                                .coerceIn(MIN_QUESTION_COUNT, MAX_QUESTION_COUNT),
                            estimatedMinutes = topicJson
                                .optInt("estimatedMinutes", DEFAULT_ESTIMATED_MINUTES)
                                .coerceIn(MIN_ESTIMATED_MINUTES, MAX_ESTIMATED_MINUTES),
                            completedQuestionCount = 0,
                            accuracyPercent = 0,
                            isCompleted = false
                        )
                    }
                }
            }
    }

    private fun PracticePriority.topicCountRange(): IntRange {
        return when (this) {
            PracticePriority.High -> 10..15
            PracticePriority.Medium -> 5..7
            PracticePriority.Low -> 5..7
        }
    }


    private fun String.toPracticeDifficulty(): PracticeDifficulty {
        return when (trim().lowercase()) {
            "advanced" -> PracticeDifficulty.Advanced
            "intermediate", "medium" -> PracticeDifficulty.Intermediate
            else -> PracticeDifficulty.Beginner
        }
    }

    private fun String.extractJsonObject(): String {
        val cleaned = replace("```json", "")
            .replace("```", "")
            .trim()

        val startIndex = cleaned.indexOf('{')
        val endIndex = cleaned.lastIndexOf('}')

        require(startIndex in 0..<endIndex) {
            "Gemini response did not contain valid topic JSON."
        }

        return cleaned.substring(startIndex, endIndex + 1)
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
        const val DEFAULT_QUESTION_COUNT = 10
        const val MIN_QUESTION_COUNT = 5
        const val MAX_QUESTION_COUNT = 20
        const val DEFAULT_ESTIMATED_MINUTES = 12
        const val MIN_ESTIMATED_MINUTES = 8
        const val MAX_ESTIMATED_MINUTES = 30
    }
}