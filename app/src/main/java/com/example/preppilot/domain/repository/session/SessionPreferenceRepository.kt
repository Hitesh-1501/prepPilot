package com.example.preppilot.domain.repository.session

import com.example.preppilot.domain.model.session.CachedSessionDestination

interface SessionPreferenceRepository {
    suspend fun getLastDestination(): CachedSessionDestination?
    suspend fun saveLastDestination(destination: CachedSessionDestination)
    suspend fun clearLastDestination()
}