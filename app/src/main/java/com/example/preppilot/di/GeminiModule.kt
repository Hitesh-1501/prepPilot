package com.example.preppilot.di

import com.example.preppilot.data.gemini.GeminiResumeExtractionRepository
import com.example.preppilot.domain.repository.resume.ResumeExtractionRepository
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)

object GeminiClientModule {
    @Provides
    @Singleton
    fun provideGeminiGenerativeModel(): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(GEMINI_FLASH_MODEL)

    private const val GEMINI_FLASH_MODEL = "gemini-3.5-flash"

}

@Module
@InstallIn(SingletonComponent::class)
abstract class GeminiRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindResumeExtractionRepository(
        repository: GeminiResumeExtractionRepository
    ): ResumeExtractionRepository
}