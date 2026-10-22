package com.example.preppilot.domain.model.practice

data class PracticeQuestionCacheBundle (
    val userId: String = "",
    val topicId: String = "",
    val topicTitle: String = "",
    val topicDifficulty: PracticeDifficulty =
        PracticeDifficulty.Beginner,
    val questions: List<PracticeQuestion> = emptyList(),
    val generatedAt: Long = 0L,
    val updatedAt: Long = 0L,
    val refreshRequired: Boolean = false
)