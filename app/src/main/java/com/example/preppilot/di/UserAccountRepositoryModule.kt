package com.example.preppilot.di

import com.example.preppilot.data.repository.FirebaseUserAccountRepository
import com.example.preppilot.domain.repository.user.UserAccountRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UserAccountRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindUserAccountRepository(
        firebaseUserAccountRepository: FirebaseUserAccountRepository
    ): UserAccountRepository
}