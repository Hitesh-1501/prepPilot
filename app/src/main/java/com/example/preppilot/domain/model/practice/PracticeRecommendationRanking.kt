package com.example.preppilot.domain.model.practice

data class PracticeRecommendationRanking(
    val categoryId: String,
    val priority: PracticePriority,
    val reason: String
)

