package com.example.preppilot.core.ui

import androidx.compose.runtime.Composable

@Composable
fun <T> ScreenStateHandler(
    uiState: UiState<T>,
    onIdle: @Composable (() -> Unit)? = null,
    loadingContent: @Composable () -> Unit,
    emptyContent: @Composable () -> Unit,
    noInternetContent: @Composable () -> Unit,
    errorContent: @Composable (message: String) -> Unit,
    successContent: @Composable (data: T) -> Unit
){

    when(uiState) {
        UiState.Idle -> {
            onIdle?.invoke()
        }
        UiState.Loading -> {
            loadingContent()
        }

        UiState.Empty -> {
            emptyContent()
        }

        UiState.NoInternet -> {
            noInternetContent()
        }

        is UiState.Error -> {
            errorContent(uiState.message)
        }

        is UiState.Success -> {
            successContent(uiState.data)
        }
    }
}