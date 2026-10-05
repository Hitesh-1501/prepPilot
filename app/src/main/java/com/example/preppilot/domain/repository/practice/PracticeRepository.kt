package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.PracticeAnswer
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticeFeedback
import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.model.practice.PracticeResult
import com.example.preppilot.domain.model.practice.PracticeSession
import com.example.preppilot.domain.model.practice.PracticeTopic

interface PracticeRepository {
    suspend fun getCachedRecommendedCategories(
        userId: String
    ): Result<List<PracticeCategory>?>

    suspend fun generateRecommendedCategories(
        userId: String
    ): Result<List<PracticeCategory>>

    suspend fun getExploreCategories(): Result<List<PracticeCategory>>

    suspend fun getTopicsByCategory(
        categoryId: String
    ): Result<List<PracticeTopic>>

    suspend fun getQuestionsByTopic(
        topicId: String
    ): Result<List<PracticeQuestion>>

    suspend fun startPracticeSession(
        userId: String,
        categoryId: String,
        topicId: String
    ): Result<PracticeSession>

    suspend fun submitPracticeAnswer(
        sessionId: String,
        answer: PracticeAnswer
    ): Result<PracticeFeedback>

    suspend fun completePracticeSession(
        sessionId: String
    ): Result<PracticeResult>

    suspend fun getPracticeSession(
        sessionId: String
    ): Result<PracticeSession?>

    suspend fun getUserPracticeHistory(
        userId: String
    ): Result<List<PracticeSession>>

}