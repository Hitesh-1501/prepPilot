package com.example.preppilot.di

import com.example.preppilot.data.repository.FirebaseAuthRepository
import com.example.preppilot.data.repository.FirebasePhoneAuthRepository
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.auth.PhoneAuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        repository: FirebaseAuthRepository
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPhoneAuthRepository(
        repository: FirebasePhoneAuthRepository
    ): PhoneAuthRepository
}