package com.example.preppilot.presentation.practice

sealed interface PracticeSessionSummaryUiState {

    data object Loading : PracticeSessionSummaryUiState

    data class Content(
        val summary: PracticeSessionSummaryUi
    ) : PracticeSessionSummaryUiState

    data class Error(
        val message: String
    ) : PracticeSessionSummaryUiState
}

data class PracticeSessionSummaryUi(
    val topicTitle: String,
    val totalQuestions: Int,
    val correctAnswers: Int,
    val incorrectAnswers: Int,
    val accuracyPercent: Int,
    val timeTaken: String,
    val averageTimePerQuestion: String,
    val difficultyResults: List<DifficultyResultUi>,
    val improvementTopics: List<String>
)

data class DifficultyResultUi(
    val title: String,
    val completedQuestions: Int,
    val totalQuestions: Int,
    val progressPercent: Int
)