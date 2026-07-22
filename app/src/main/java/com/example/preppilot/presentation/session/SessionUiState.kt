package com.example.preppilot.presentation.session

sealed interface SessionUiState {
    data object Loading: SessionUiState

    data object ProfileCompleted: SessionUiState
    data object ProfileIncomplete: SessionUiState
    data object Unauthenticated: SessionUiState
}