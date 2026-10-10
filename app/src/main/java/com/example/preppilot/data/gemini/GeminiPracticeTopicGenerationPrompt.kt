package com.example.preppilot.data.gemini

import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.model.user.UserProfile

object GeminiPracticeTopicGenerationPrompt {

    fun build(
        recommendation: PracticeCategory,
        profile: UserProfile
    ): String {
        val topicRange = recommendation.priority.topicCountRange()

        return """
            You are PrepPilot's practice curriculum planner.

            Create a focused list of practice topics for one personalized
            interview-preparation recommendation.

            Student profile:
            targetRole: "${profile.targetRole.cleanForPrompt()}"
            preferredDomain: "${profile.preferredDomain.cleanForPrompt()}"
            technicalSkills: ${profile.technicalSkills.cleanListForPrompt()}
            softSkills: ${profile.softSkills.cleanListForPrompt()}
            customSkills: ${profile.customSkills.cleanListForPrompt()}

            Selected recommendation:
            title: "${recommendation.title.cleanForPrompt()}"
            description: "${recommendation.description.cleanForPrompt()}"
            reason: "${recommendation.recommendationReason.cleanForPrompt()}"
            priority: "${recommendation.priority}"

            Rules:
            - Return between ${topicRange.first} and ${topicRange.last} topics.
            - Topics must be specific subtopics of the selected recommendation.
            - Do not return generic labels such as "DSA", "Database", "Networking",
              "Operating System", "OOP", or "Behavioral".
            - Cover Beginner, Intermediate, and Advanced difficulty levels.
            - Include at least one topic for every difficulty level.
            - Do not repeat a subject using different wording.
            - Each topic must contain 5 to 20 questions.
            - estimatedMinutes must be between 8 and 30.
            - Do not include progress, accuracy, completed counts, or user scores.
            - Return only valid JSON. Do not use markdown or code fences.

            JSON schema:
            {
              "topics": [
                {
                  "title": "Kotlin null safety",
                  "description": "Nullable types, safe calls, Elvis operator, and smart casts.",
                  "difficulty": "Beginner",
                  "questionCount": 10,
                  "estimatedMinutes": 12
                }
              ]
            }
        """.trimIndent()
    }

    private fun PracticePriority.topicCountRange(): IntRange {
        return when (this) {
            PracticePriority.High -> 10..15
            PracticePriority.Medium -> 5..7
            PracticePriority.Low -> 5..7
        }
    }

    private fun String.cleanForPrompt(): String {
        return replace("\n", " ")
            .replace("\r", " ")
            .trim()
            .take(180)
    }

    private fun List<String>.cleanListForPrompt(): String {
        return joinToString(
            prefix = "[",
            postfix = "]"
        ) { skill ->
            "\"${skill.cleanForPrompt()}\""
        }
    }
}