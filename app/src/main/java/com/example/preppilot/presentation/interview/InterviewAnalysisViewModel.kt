package com.example.preppilot.presentation.interview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class InterviewAnalysisViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(InterviewAnalysisUiState())
    val uiState: StateFlow<InterviewAnalysisUiState> = _uiState.asStateFlow()

    init {
        startAnalysis()
    }

    private fun startAnalysis() {
        viewModelScope.launch {
            interviewAnalysisSteps.indices.forEach { index ->
                delay(900.milliseconds)
                _uiState.value = _uiState.value.copy(
                    completedStepCount = index + 1
                )
            }
            delay(500.milliseconds)
            _uiState.value = _uiState.value.copy(
                isComplete = true
            )
        }
    }
}