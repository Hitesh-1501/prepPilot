package com.example.preppilot.domain.model.practice

data class PracticeRecommendationRanking(
    val id: String,
    val title: String,
    val description: String,
    val priority: PracticePriority,
    val reason: String
)

