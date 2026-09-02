package com.example.preppilot.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.preppilot.domain.model.session.CachedSessionDestination
import com.example.preppilot.domain.repository.session.SessionPreferenceRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore by preferencesDataStore(name = "session_preferences")
@Singleton
class DataStoreSessionPreferenceRepository @Inject constructor(
    @ApplicationContext private val context: Context
): SessionPreferenceRepository{

    override suspend fun getLastDestination(): CachedSessionDestination? {
        val value = context.sessionDataStore.data
            .map { preferences -> preferences[LAST_DESTINATION_KEY] }
            .firstOrNull()

        return CachedSessionDestination.fromValue(value)
    }

    override suspend fun saveLastDestination(destination: CachedSessionDestination) {
       context.sessionDataStore.edit { preferences ->
           preferences[LAST_DESTINATION_KEY] = destination.value
       }
    }

    override suspend fun clearLastDestination() {
        context.sessionDataStore.edit { preferences ->
            preferences.remove(LAST_DESTINATION_KEY)
        }
    }

    private companion object {
        val LAST_DESTINATION_KEY = stringPreferencesKey("last_session_destination")
    }

}