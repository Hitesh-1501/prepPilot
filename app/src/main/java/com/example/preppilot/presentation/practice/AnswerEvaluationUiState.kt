package com.example.preppilot.presentation.practice

data class AnswerEvaluationUiState(
    val completedStepCount: Int = 0,
    val isComplete: Boolean = false
)

val evaluationSteps = listOf(
    "Understanding the question",
    "Checking correctness",
    "Evaluating explanation",
    "Generating feedback"
)