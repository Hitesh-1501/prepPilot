package com.example.preppilot.presentation.interview

enum class InterviewDifficulty {
    Beginner,
    Intermediate,
    Advanced
}

enum class InterviewAnswerMode {
    Text,
    Voice,
    Calling
}

data class InterviewSetupUiState(
    val interviewType: InterviewType,
    val targetJobRole: String = "",
    val difficulty: InterviewDifficulty = InterviewDifficulty.Intermediate,
    val questionCount: Int = 10,
    val selectedFocusAreas: Set<String> = emptySet(),
    val answerMode: InterviewAnswerMode = InterviewAnswerMode.Text,
    val durationMinutes: Int = 15,
    val isAddingFocusArea: Boolean = false,
    val focusAreaDraft: String = "",
    val saveSession: Boolean = true
)