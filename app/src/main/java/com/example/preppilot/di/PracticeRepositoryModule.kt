package com.example.preppilot.di

import com.example.preppilot.data.repository.LocalPracticeRepository
import com.example.preppilot.domain.repository.practice.PracticeRepository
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
}