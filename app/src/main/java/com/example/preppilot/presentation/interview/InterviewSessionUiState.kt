package com.example.preppilot.presentation.interview

data class InterviewSessionUiState(
    val interviewType: InterviewType,
    val targetJobRole: String,
    val answerMode: InterviewAnswerMode,
    val totalQuestions: Int,
    val currentQuestionIndex: Int = 0,
    val questions: List<String> = emptyList(),
    val answers: Map<Int, String> = emptyMap(),
    val remainingSeconds: Int = 15 * 60
) {
    val currentQuestion: String
        get() = questions.getOrElse(currentQuestionIndex) { "" }

    val currentAnswer: String
        get() = answers[currentQuestionIndex].orEmpty()

    val isFirstQuestion: Boolean
        get() = currentQuestionIndex == 0

    val isLastQuestion: Boolean
        get() = currentQuestionIndex == totalQuestions - 1

    val progress: Float
        get() = (currentQuestionIndex + 1).toFloat() / totalQuestions.coerceAtLeast(1)

    val formattedTime: String
        get() {
            val minutes = remainingSeconds / 60
            val seconds = remainingSeconds % 60
            return "%02d:%02d".format(minutes, seconds)
        }
}