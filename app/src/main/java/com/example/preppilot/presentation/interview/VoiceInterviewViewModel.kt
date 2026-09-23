package com.example.preppilot.presentation.interview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class VoiceInterviewViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(VoiceInterviewUiState())
    val uiState: StateFlow<VoiceInterviewUiState> = _uiState.asStateFlow()

    fun toggleRecording() {
        _uiState.value = if (_uiState.value.isListening) {
            VoiceInterviewUiState(
                isListening = false,
                hasRecordedAnswer = true
            )
        } else {
            VoiceInterviewUiState(
                isListening = true,
                hasRecordedAnswer = false
            )
        }
    }
    fun resetForNextQuestion() {
        _uiState.value = VoiceInterviewUiState()
    }

}