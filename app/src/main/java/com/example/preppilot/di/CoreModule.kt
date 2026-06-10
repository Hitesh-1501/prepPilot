package com.example.preppilot.di

import com.example.preppilot.core.network.ConnectivityNetworkMonitor
import com.example.preppilot.core.network.NetworkMonitor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {
    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        networkMonitor: ConnectivityNetworkMonitor
    ): NetworkMonitor
}