package com.example.preppilot.presentation.interview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class InterviewTypeViewModel @Inject constructor() : ViewModel()  {
    private val _uiState = MutableStateFlow(InterviewTypeUiState())
    val uiState: StateFlow<InterviewTypeUiState> = _uiState.asStateFlow()

    fun selectInterviewType(type: InterviewType) {
        _uiState.value = _uiState.value.copy(selectedType = type)
    }
}