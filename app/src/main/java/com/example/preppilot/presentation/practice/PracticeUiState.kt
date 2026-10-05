package com.example.preppilot.presentation.practice

sealed interface PracticeUiState{
    data object Loading : PracticeUiState

    data class Content (
        val recommendations: List<PracticeRecommendationUi> = emptyList(),
        val practiceModes: List<PracticeModeUi> = emptyList(),
        val selectedRecommendationTitle: String? = null,
        val selectedPracticeModeTitle: String? = null,
        val isGeneratingRecommendations: Boolean = false,
    ) : PracticeUiState

    data object  Empty : PracticeUiState
    data class Error(val message: String) : PracticeUiState

}