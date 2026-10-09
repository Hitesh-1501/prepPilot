package com.example.preppilot.domain.model.practice

data class AiPracticeTopicBundle(
    val userId: String = "",
    val recommendationId: String = "",
    val recommendationTitle: String = "",
    val recommendationDescription: String = "",
    val recommendationReason: String = "",
    val priority: PracticePriority = PracticePriority.Medium,
    val profileSignature: String = "",
    val topics: List<AiPracticeTopic> = emptyList(),
    val generatedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val refreshRequired: Boolean = false
)

data class AiPracticeTopic(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val difficulty: PracticeDifficulty = PracticeDifficulty.Beginner,
    val questionCount: Int = 0,
    val completedQuestionCount: Int = 0,
    val accuracyPercent: Int = 0,
    val estimatedMinutes: Int = 0,
    val isCompleted: Boolean = false
) {
    val progressPercent: Int
        get() = if (questionCount <= 0) {
            0
        } else {
            (completedQuestionCount * 100 / questionCount).coerceIn(0, 100)
        }
}