package com.example.preppilot.presentation.auth

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject


@HiltViewModel
class AuthViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun continueAsPlaceHolderUser() {
        _uiState.update {
            it.copy(
                isLoading = false,
                isAuthenticated = true,
                errorMessage = null
            )
        } }

    fun resetAuthState() {
        _uiState.update {
            it.copy(
                isLoading = false,
                isAuthenticated = false,
                errorMessage = null
            )
        }
    }
}