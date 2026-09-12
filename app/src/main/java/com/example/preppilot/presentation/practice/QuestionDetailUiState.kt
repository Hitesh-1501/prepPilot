package com.example.preppilot.presentation.practice

sealed interface QuestionDetailUiState {

    data object Loading : QuestionDetailUiState

    data class Content(
        val question: PracticeQuestionDetailUi,
        val answer: String = "",
        val submissionState: AnswerSubmissionState = AnswerSubmissionState.Idle
    ) : QuestionDetailUiState {
        val canSubmit: Boolean
            get() = answer.isNotBlank()
    }

    data class Error(
        val message: String
    ) : QuestionDetailUiState
}

data class PracticeQuestionDetailUi(
    val id: String,
    val topicId: String,
    val categoryId: String,
    val number: Int,
    val totalQuestions: Int,
    val question: String,
    val difficulty: PracticeTopicDifficultyFilter,
    val typeLabel: String,
    val options: List<String>
) {
    val isMultipleChoice: Boolean
        get() = options.isNotEmpty()
}

enum class AnswerSubmissionState {
    Idle,
    Submitted
}