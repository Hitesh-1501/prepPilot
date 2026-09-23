package com.example.preppilot.presentation.interview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class CallingInterviewViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(CallingInterviewUiState())
    val uiState: StateFlow<CallingInterviewUiState> = _uiState.asStateFlow()

    fun toggleMute() {
        _uiState.value = _uiState.value.copy(
            isMuted = !_uiState.value.isMuted
        )
    }

    fun toggleSpeaker() {
        _uiState.value = _uiState.value.copy(
            isSpeakerEnabled = !_uiState.value.isSpeakerEnabled
        )
    }
}