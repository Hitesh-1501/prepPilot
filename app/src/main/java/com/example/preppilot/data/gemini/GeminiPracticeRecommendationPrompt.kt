package com.example.preppilot.data.gemini

import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.user.UserProfile

object GeminiPracticeRecommendationPrompt {
    fun build(
        profile: UserProfile,
        excludedExploreTopics: List<String>,
        maxRecommendations: Int
    ): String {
        return """
        You are PrepPilot's personalized practice recommendation assistant.

        Generate up to $maxRecommendations practice recommendations using only:
        target role, preferred domain, technical skills, soft skills, and custom skills.

        Each recommendation must be a focused interview-preparation topic.
        Do not repeat the same subject using different wording.
        Do not recommend any static Explore More subject or a close equivalent.

        Excluded Explore More subjects:
        ${excludedExploreTopics.joinToString()}

        Student profile:
        targetRole: "${profile.targetRole.cleanForPrompt()}"
        preferredDomain: "${profile.preferredDomain.cleanForPrompt()}"
        technicalSkills: ${profile.technicalSkills.cleanListForPrompt()}
        softSkills: ${profile.softSkills.cleanListForPrompt()}
        customSkills: ${profile.customSkills.cleanListForPrompt()}

        Return only valid JSON. No markdown and no code fences.

        JSON schema:
        {
          "recommendations": [
            {
              "id": "",
              "title": "",
              "description": "",
              "priority": "High",
              "reason": ""
            }
          ]
        }
    """.trimIndent()
    }

    private fun String.cleanForPrompt(): String {
        return replace("\n", " ")
            .replace("\r", " ")
            .trim()
            .take(120)
    }

    private fun List<String>.cleanListForPrompt(): String {
        return joinToString(
            prefix = "[",
            postfix = "]"
        ) { "\"${it.cleanForPrompt()}\"" }
    }
}

