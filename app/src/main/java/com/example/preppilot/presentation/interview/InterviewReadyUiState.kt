package com.example.preppilot.presentation.interview

data class InterviewReadyUiState(
    val interviewType: InterviewType,
    val targetJobRole: String,
    val difficulty: InterviewDifficulty,
    val questionCount: Int,
    val focusAreas: List<String>,
    val answerMode: InterviewAnswerMode,
    val durationMinutes: Int,
    val saveSession: Boolean
)