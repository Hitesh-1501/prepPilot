package com.example.preppilot.domain.repository.practice

import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.model.practice.PracticeQuestionCacheBundle

interface PracticeQuestionCacheRepository{

    suspend fun  getQuestionBundle(
        userId: String,
        topicId: String
    ): Result<PracticeQuestionCacheBundle?>

    suspend fun saveQuestionBundle(
        bundle: PracticeQuestionCacheBundle
    ): Result<Unit>

    suspend fun updateQuestions(
        userId: String,
        topicId: String,
        questions: List<PracticeQuestion>
    ): Result<Unit>

    suspend fun invalidateQuestionBundle(
        userId: String,
        topicId: String
    ): Result<Unit>

}