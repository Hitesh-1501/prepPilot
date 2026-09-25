package com.example.preppilot.presentation.interview

data class InterviewAnalysisUiState(
    val completedStepCount: Int = 0,
    val isComplete: Boolean = false
)

val interviewAnalysisSteps = listOf(
    "Understanding your answers",
    "Analyzing communication",
    "Evaluating content and relevance",
    "Generating detailed feedback"
)