package com.example.preppilot.core.ui

sealed interface UiState<out T> {
    data object Idle: UiState<Nothing>
    data object Loading: UiState<Nothing>
    data object Empty : UiState<Nothing>
    data object NoInternet : UiState<Nothing>

    data class Success<T>(
        val data: T
    ): UiState<T>

    data class Error(
        val message: String
    ): UiState<Nothing>

}