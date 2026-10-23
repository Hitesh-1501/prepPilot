package com.example.preppilot.data.gemini

import com.example.preppilot.domain.model.practice.PracticeTopic
import com.example.preppilot.domain.model.user.UserProfile

object GeminiPracticeQuestionPrompt {

    fun build(
        topic: PracticeTopic,
        profile: UserProfile
    ): String {
        return """
            You are PrepPilot's AI practice question generator.

            Generate exactly ${topic.questionCount} interview-practice questions
            for the selected topic.

            Topic:
            title: "${topic.title.cleanForPrompt()}"
            description: "${topic.description.cleanForPrompt()}"
            difficulty: "${topic.difficulty.name}"

            Student profile:
            targetRole: "${profile.targetRole.cleanForPrompt()}"
            preferredDomain: "${profile.preferredDomain.cleanForPrompt()}"
            technicalSkills: ${profile.technicalSkills.cleanListForPrompt()}
            softSkills: ${profile.softSkills.cleanListForPrompt()}
            customSkills: ${profile.customSkills.cleanListForPrompt()}

            Rules:
            - Questions must be directly related to the selected topic.
            - Match the requested topic difficulty.
            - Do not repeat questions.
            - Use a mixture of Text, MultipleChoice, Coding, and ScenarioBased
              questions when appropriate.
            - MultipleChoice questions must contain exactly four options.
            - Text, Coding, and ScenarioBased questions must use an empty options array.
            - Every question must contain a correct expectedAnswer.
            - Keep expectedAnswer concise but useful for evaluation.
            - Return only valid JSON.
            - Do not return markdown or code fences.

            JSON schema:
            {
              "questions": [
                {
                  "question": "What is ...?",
                  "type": "MultipleChoice",
                  "difficulty": "${topic.difficulty.name}",
                  "expectedAnswer": "The correct answer is ...",
                  "options": [
                    "Option A",
                    "Option B",
                    "Option C",
                    "Option D"
                  ],
                  "hints": [
                    "Think about ..."
                  ],
                  "tags": [
                    "concept"
                  ]
                }
              ]
            }
        """.trimIndent()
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
        ) { item ->
            "\"${item.cleanForPrompt()}\""
        }
    }
}