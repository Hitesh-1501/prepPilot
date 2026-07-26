package com.example.preppilot.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.usecase.profile.IsProfileCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val isProfileCompletedUseCase: IsProfileCompletedUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow<SessionUiState>(
        if (authRepository.isUserLoggedIn()) SessionUiState.Loading else SessionUiState.Unauthenticated
    )
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value == SessionUiState.Loading) {
            checkProfileCompletion()
        }
    }

    fun refreshSession() {
        val isLoggedIn = authRepository.isUserLoggedIn()
        if (isLoggedIn) {
            checkProfileCompletion()
        } else {
            _uiState.value = SessionUiState.Unauthenticated
        }
    }

    private fun checkProfileCompletion() {
        val userId = authRepository.currentUserId
        if(userId.isNullOrBlank()) {
            _uiState.value = SessionUiState.Unauthenticated
            return
        }

        viewModelScope.launch {
            _uiState.value = SessionUiState.Loading
            val isProfileCompleted = isProfileCompletedUseCase(userId).getOrDefault(false)
            _uiState.value = if(isProfileCompleted) {
                SessionUiState.ProfileCompleted
            } else {
                SessionUiState.ProfileIncomplete
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = SessionUiState.Unauthenticated
    }
}
