package com.example.preppilot.presentation.practice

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
class AnswerEvaluationViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(AnswerEvaluationUiState())
    val uiState: StateFlow<AnswerEvaluationUiState> = _uiState.asStateFlow()

    init {
        startEvaluationAnimation()
    }

    private fun startEvaluationAnimation() {
        viewModelScope.launch {
            evaluationSteps.indices.forEach { index ->
                delay(900L.milliseconds)
                _uiState.value = _uiState.value.copy(
                    completedStepCount = index + 1
                )
            }
            delay(600L.milliseconds)
            _uiState.value = _uiState.value.copy(
                isComplete = true
            )
        }
    }
}