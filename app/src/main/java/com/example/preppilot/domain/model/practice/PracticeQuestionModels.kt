package com.example.preppilot.domain.model.practice

enum class PracticeQuestionStatus {
    Unattempted,
    InProgress,
    Correct,
    Incorrect
}

enum class PracticeQuizSessionStatus {
    NotStarted,
    InProgress,
    Completed
}

data class PracticeQuestionProgress(
    val questionId: String = "",
    val status: PracticeQuestionStatus =
        PracticeQuestionStatus.Unattempted,
    val selectedOption: String = "",
    val answerText: String = "",
    val score: Int = 0,
    val feedback: String = "",
    val answeredAt: Long? = null
)

data class PracticeQuizSession(
    val id: String = "",
    val userId: String = "",
    val topicId: String = "",
    val status: PracticeQuizSessionStatus =
        PracticeQuizSessionStatus.NotStarted,
    val currentQuestionIndex: Int = 0,
    val totalQuestions: Int = 0,
    val attemptedQuestions: Int = 0,
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
    val questionProgress: List<PracticeQuestionProgress> = emptyList(),
    val startedAt: Long? = null,
    val updatedAt: Long = 0L,
    val completedAt: Long? = null
) {
    val completionPercent: Int
        get() = if (totalQuestions <= 0) {
            0
        } else {
            (attemptedQuestions * 100 / totalQuestions)
                .coerceIn(0, 100)
        }

    val accuracyPercent: Int
        get() = if (attemptedQuestions <= 0) {
            0
        } else {
            (correctAnswers * 100 / attemptedQuestions)
                .coerceIn(0, 100)
        }

    val hasStarted: Boolean
        get() = status != PracticeQuizSessionStatus.NotStarted

    val isCompleted: Boolean
        get() = status == PracticeQuizSessionStatus.Completed
}