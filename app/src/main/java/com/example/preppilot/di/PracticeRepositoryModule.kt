package com.example.preppilot.di

import com.example.preppilot.data.repository.LocalPracticeRepository
import com.example.preppilot.domain.repository.practice.PracticeRepository
import com.example.preppilot.data.gemini.GeminiPracticeRecommendationRepository
import com.example.preppilot.data.gemini.GeminiPracticeTopicGenerationRepository
import com.example.preppilot.data.repository.FirebaseAiPracticeTopicCacheRepository
import com.example.preppilot.domain.repository.practice.PracticeRecommendationRepository
import com.example.preppilot.data.repository.FirebasePracticeRecommendationCacheRepository
import com.example.preppilot.domain.repository.practice.AiPracticeTopicCacheRepository
import com.example.preppilot.domain.repository.practice.AiPracticeTopicGenerationRepository
import com.example.preppilot.domain.repository.practice.PracticeRecommendationCacheRepository
import com.example.preppilot.data.repository.FirebasePracticeQuestionCacheRepository
import com.example.preppilot.domain.repository.practice.PracticeQuestionCacheRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PracticeRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindPracticeRepository(
        repository: LocalPracticeRepository
    ): PracticeRepository

    @Binds
    @Singleton
    abstract fun bindPracticeRecommendationRepository(
        repository: GeminiPracticeRecommendationRepository
    ): PracticeRecommendationRepository

    @Binds
    @Singleton
    abstract fun bindPracticeRecommendationCacheRepository(
        repository: FirebasePracticeRecommendationCacheRepository
    ): PracticeRecommendationCacheRepository

    @Binds
    @Singleton
    abstract fun bindAiPracticeTopicCacheRepository(
        repository: FirebaseAiPracticeTopicCacheRepository
    ): AiPracticeTopicCacheRepository

    @Binds
    @Singleton
    abstract fun bindAiPracticeTopicGenerationRepository(
        repository: GeminiPracticeTopicGenerationRepository
    ): AiPracticeTopicGenerationRepository

    @Binds
    @Singleton
    abstract fun bindPracticeQuestionCacheRepository(
        repository: FirebasePracticeQuestionCacheRepository
    ): PracticeQuestionCacheRepository
}