package com.example.preppilot.presentation.session

sealed interface SessionUiState {
    data object Loading: SessionUiState
    data object Authenticated: SessionUiState
    data object Unauthenticated: SessionUiState
}