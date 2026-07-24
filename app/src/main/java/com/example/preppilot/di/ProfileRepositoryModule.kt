package com.example.preppilot.di

import com.example.preppilot.data.repository.FirebaseProfileRepository
import com.example.preppilot.domain.repository.profilesetup.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ProfileRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        repository: FirebaseProfileRepository
    ): ProfileRepository
}