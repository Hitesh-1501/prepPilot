package com.example.preppilot.presentation.practice

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class PracticeViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow<PracticeUiState>(PracticeUiState.Loading)
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        loadPracticeHome()
    }

    fun loadPracticeHome() {
        val recommendations = PracticeSampleData.recommendations
        val practiceModes = PracticeSampleData.practiceModes

        _uiState.value = if (recommendations.isEmpty() && practiceModes.isEmpty()) {
            PracticeUiState.Empty
        } else {
            PracticeUiState.Content(
                recommendations = recommendations,
                practiceModes = practiceModes
            )
        }
    }

    fun onRecommendationSelected(recommendation: PracticeRecommendationUi) {
        _uiState.update { state ->
            if (state is PracticeUiState.Content) {
                state.copy(selectedRecommendationTitle = recommendation.title)
            } else {
                state
            }
        }
    }

    fun onPracticeModeSelected(mode: PracticeModeUi) {
        _uiState.update { state ->
            if (state is PracticeUiState.Content) {
                state.copy(selectedPracticeModeTitle = mode.title)
            } else {
                state
            }
        }
    }
    fun retry() {
        loadPracticeHome()
    }

}