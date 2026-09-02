package com.example.preppilot.di

import com.example.preppilot.data.repository.DataStoreSessionPreferenceRepository
import com.example.preppilot.domain.repository.session.SessionPreferenceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class SessionPreferenceModule {
    @Binds
    @Singleton
    abstract  fun bindSessionPreferenceRepository(
        repository: DataStoreSessionPreferenceRepository
    ): SessionPreferenceRepository
}