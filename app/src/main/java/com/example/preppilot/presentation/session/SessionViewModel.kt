package com.example.preppilot.presentation.session

import androidx.lifecycle.ViewModel
import com.example.preppilot.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authRepository: AuthRepository
): ViewModel() {

    private val _uiState = MutableStateFlow<SessionUiState>(SessionUiState.Loading)
    val uiState: StateFlow<SessionUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    private fun checkSession() {
        _uiState.value = if(authRepository.isUserLoggedIn()) {
            SessionUiState.Authenticated
        } else {
            SessionUiState.Unauthenticated
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = SessionUiState.Unauthenticated
    }
}