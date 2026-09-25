package com.example.preppilot.presentation.interview

data class InterviewSummaryUiState(
    val totalQuestions: Int = 10,
    val correctAnswers: Int = 8,
    val incorrectAnswers: Int = 2,
    val overallScore: Int = 80,
    val timeTaken: String = "12 min 45 sec",
    val averageTimePerQuestion: String = "1 min 16 sec",
    val performanceTopics: List<InterviewPerformanceTopic> = listOf(
        InterviewPerformanceTopic("Communication", 88),
        InterviewPerformanceTopic("Confidence", 82),
        InterviewPerformanceTopic("Problem Solving", 80),
        InterviewPerformanceTopic("Leadership", 90)
    )
)

data class InterviewPerformanceTopic(
    val title: String,
    val score: Int
)