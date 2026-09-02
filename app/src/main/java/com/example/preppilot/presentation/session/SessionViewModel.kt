package com.example.preppilot.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.session.CachedSessionDestination
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.session.SessionPreferenceRepository
import com.example.preppilot.domain.usecase.profile.IsProfileCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val isProfileCompletedUseCase: IsProfileCompletedUseCase,
    private val sessionPreferenceRepository: SessionPreferenceRepository
): ViewModel() {


    private val initialState = if (authRepository.isUserLoggedIn()) {
        runBlocking {
            sessionPreferenceRepository.getLastDestination()?.toUiState()
        } ?: SessionUiState.Loading
    } else {
        SessionUiState.Unauthenticated
    }
    private val _uiState = MutableStateFlow<SessionUiState>(initialState)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    init {
        refreshSession(showLoading = _uiState.value == SessionUiState.Loading)
    }

    fun refreshSession() {
        refreshSession(showLoading = _uiState.value == SessionUiState.Loading)
    }

    fun refreshSession(showLoading: Boolean) {
        val isLoggedIn = authRepository.isUserLoggedIn()
        if (isLoggedIn) {
            checkProfileCompletion(showLoading = showLoading)
        } else {
            _uiState.value = SessionUiState.Unauthenticated
            viewModelScope.launch {
                sessionPreferenceRepository.clearLastDestination()
            }
        }
    }

    private fun checkProfileCompletion(showLoading: Boolean) {
        val userId = authRepository.currentUserId
        if(userId.isNullOrBlank()) {
            _uiState.value = SessionUiState.Unauthenticated
            viewModelScope.launch {
                sessionPreferenceRepository.clearLastDestination()
            }
            return
        }

        viewModelScope.launch {
            if(showLoading) {
                _uiState.value = SessionUiState.Loading
            }
            val result = isProfileCompletedUseCase(userId)
            val nextState = result.fold(
                onSuccess = { isProfileCompleted ->
                    if (isProfileCompleted) {
                        SessionUiState.ProfileCompleted
                    } else {
                        SessionUiState.ProfileIncomplete
                    }
                },
                onFailure = {
                    if (_uiState.value != SessionUiState.Loading) {
                        _uiState.value
                    } else {
                        SessionUiState.ProfileIncomplete
                    }
                }
            )
            _uiState.value = nextState
            nextState.toCachedDestination()?.let { destination ->
                sessionPreferenceRepository.saveLastDestination(destination)
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = SessionUiState.Unauthenticated
        viewModelScope.launch {
            sessionPreferenceRepository.clearLastDestination()
        }
    }

    private fun CachedSessionDestination.toUiState(): SessionUiState {
        return when(this) {
            CachedSessionDestination.Unauthenticated -> SessionUiState.Unauthenticated
            CachedSessionDestination.ProfileSetup -> SessionUiState.ProfileIncomplete
            CachedSessionDestination.Dashboard -> SessionUiState.ProfileCompleted
        }
    }

    private fun SessionUiState.toCachedDestination(): CachedSessionDestination? {
        return when (this) {
            SessionUiState.Unauthenticated -> CachedSessionDestination.Unauthenticated
            SessionUiState.ProfileIncomplete -> CachedSessionDestination.ProfileSetup
            SessionUiState.ProfileCompleted -> CachedSessionDestination.Dashboard
            SessionUiState.Loading -> null
        }
    }

}
