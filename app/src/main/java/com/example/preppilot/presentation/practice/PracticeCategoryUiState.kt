package com.example.preppilot.presentation.practice

sealed interface PracticeCategoryUiState {

    data object Loading: PracticeCategoryUiState

    data class Content(
        val categoryTitle: String,
        val recommendationDescription: String = "",
        val recommendationReason: String = "",
        val topics: List<PracticeTopicUi>,
        val selectedDifficulty: PracticeTopicDifficultyFilter = PracticeTopicDifficultyFilter.All
    ): PracticeCategoryUiState

    data class Error(
        val message: String
    ) : PracticeCategoryUiState
}

data class PracticeTopicUi(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: PracticeTopicDifficultyFilter,
    val questionCount: Int,
    val completedQuestionCount: Int,
    val estimatedMinutes: Int,
    val accuracyPercent: Int = 0
) {
    val progressPercent: Int
        get() = if (questionCount == 0) {
            0
        } else {
            (completedQuestionCount * 100 / questionCount).coerceIn(0, 100)
        }
}

enum class PracticeTopicDifficultyFilter(val label: String) {
    All("All"),
    Beginner("Beginner"),
    Intermediate("Intermediate"),
    Advanced("Advanced")
}