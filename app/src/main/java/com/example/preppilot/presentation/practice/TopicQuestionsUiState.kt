package com.example.preppilot.presentation.practice

sealed interface TopicQuestionsUiState {
    data object Loading: TopicQuestionsUiState
    data class  Content(
        val topicId: String,
        val topicTitle: String,
        val questions: List<PracticeQuestionUi>,
        val selectedFilter: QuestionListFilter = QuestionListFilter.All
    ): TopicQuestionsUiState

    data class Error(
        val message: String
    ): TopicQuestionsUiState
}

data class PracticeQuestionUi(
    val id: String,
    val topicId: String,
    val categoryId: String,
    val number: Int,
    val question: String,
    val difficulty: PracticeTopicDifficultyFilter,
    val typeLabel: String,
    val status: QuestionAttemptStatus = QuestionAttemptStatus.Unattempted
)
enum class QuestionListFilter(val label: String) {
    All("All"),
    Unattempted("Unattempted"),
    Attempted("Attempted")
}


enum class QuestionAttemptStatus {
    Unattempted,
    Attempted,
    Correct
}