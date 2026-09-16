package com.example.preppilot.presentation.practice

sealed interface PracticeFeedbackUiState {

    data object Loading : PracticeFeedbackUiState

    data class Content(
        val feedback: PracticeFeedbackUi
    ) : PracticeFeedbackUiState

    data class Error(
        val message: String
    ) : PracticeFeedbackUiState
}

data class PracticeFeedbackUi(
    val topicId: String,
    val nextQuestionId: String?,
    val questionNumber: Int,
    val totalQuestions: Int,
    val isCorrect: Boolean,
    val selectedAnswer: String,
    val explanation: String,
    val keyTakeaway: String,
    val incorrectOptions: List<String>
)
