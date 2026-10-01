package com.example.preppilot.data.gemini

import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.user.UserProfile

object GeminiPracticeRecommendationPrompt {
    fun build(
        profile: UserProfile,
        allowedCategories: List<PracticeCategory>,
        maxRecommendations: Int
    ): String {
        val allowedCategoryText = allowedCategories.joinToString("\n") { category ->
            "- id: ${category.id}, title: ${category.title}, description: ${category.description}"
        }

        return """
            You are PrepPilot's practice recommendation assistant.

            Recommend practice categories for a student using only their target role,
            preferred domain, technical skills, soft skills, and custom skills.

            Do not recommend a category outside the allowed category list.
            Return at most $maxRecommendations recommendations.
            Prefer categories that are relevant to the student's profile.
            Assign High, Medium, or Low priority.
            Do not include personal information, resume content, email, phone number, or name.

            Student profile:
            targetRole: "${profile.targetRole.cleanForPrompt()}"
            preferredDomain: "${profile.preferredDomain.cleanForPrompt()}"
            technicalSkills: ${profile.technicalSkills.cleanListForPrompt()}
            softSkills: ${profile.softSkills.cleanListForPrompt()}
            customSkills: ${profile.customSkills.cleanListForPrompt()}

            Allowed categories:
            $allowedCategoryText

            Return only valid JSON. Do not add markdown or explanations outside JSON.

            JSON schema:
            {
              "recommendations": [
                {
                  "categoryId": "",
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