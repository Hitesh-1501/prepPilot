package com.example.preppilot.presentation.practice

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.practice.PracticePriority as DomainPracticePriority
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.usecase.practice.GetExplorePracticeCategoriesUseCase
import com.example.preppilot.domain.usecase.practice.GetRecommendedPracticeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val getRecommendedPractice: GetRecommendedPracticeUseCase,
    private val getExplorePracticeCategories: GetExplorePracticeCategoriesUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow<PracticeUiState>(PracticeUiState.Loading)
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        loadPracticeHome()
    }

    fun loadPracticeHome() {
        viewModelScope.launch {
            _uiState.value = PracticeUiState.Loading

            val (recommendationsResult, exploreResult) = coroutineScope {
                val recommendations = async { getRecommendedPractice() }
                val exploreCategories = async { getExplorePracticeCategories() }

                recommendations.await() to exploreCategories.await()
            }
            val error = recommendationsResult.exceptionOrNull() ?: exploreResult.exceptionOrNull()
            if (error != null) {
                _uiState.value = PracticeUiState.Error(
                    error.message ?: "Unable to load practice recommendations."
                )
                return@launch
            }
            val recommendations = recommendationsResult.getOrDefault(emptyList())
                .map { it.toRecommendationUi() }

            val practiceModes = exploreResult.getOrDefault(emptyList())
                .map { it.toPracticeModeUi() }

            _uiState.value = if(recommendations.isEmpty() && practiceModes.isEmpty()){
                PracticeUiState.Empty
            }else{
                PracticeUiState.Content(
                    recommendations = recommendations,
                    practiceModes = practiceModes
                )
            }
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

    private fun PracticeCategory.toRecommendationUi(): PracticeRecommendationUi {
        return PracticeRecommendationUi(
            id = id,
            title = title,
            subtitle = description,
            priority = when (priority) {
                DomainPracticePriority.High -> PracticePriority.High
                DomainPracticePriority.Medium -> PracticePriority.Medium
                DomainPracticePriority.Low -> PracticePriority.Low
            },
            progressPercent = progressPercent,
            logoText = title.firstOrNull()?.uppercase() ?: "P",
            logoBackgroundColor = recommendationBackgroundColor(),
            logoContentColor = recommendationContentColor(),
            progressColor = recommendationProgressColor()
        )
    }

    private fun PracticeCategory.toPracticeModeUi(): PracticeModeUi {
        return PracticeModeUi(
            id = id,
            title = title,
            icon = when (id) {
                "behavioral" -> Icons.Rounded.Forum
                "hr" -> Icons.Rounded.Groups
                "system_design", "database", "os", "oops" -> Icons.Rounded.AccountTree
                else -> Icons.Rounded.Category
            },
            accentColor = recommendationProgressColor()
        )
    }

    private fun PracticeCategory.recommendationBackgroundColor(): Color {
        return when (id) {
            "kotlin" -> Color(0xFFEDE7FF)
            "jetpack_compose" -> Color(0xFFEFF5FF)
            "dsa" -> Color(0xFFFFF0D8)
            "behavioral", "hr" -> Color(0xFFE8F7EE)
            else -> Color(0xFFF1EDFF)
        }
    }

    private fun PracticeCategory.recommendationContentColor(): Color {
        return when (id) {
            "kotlin" -> Color(0xFFFF6A3D)
            "jetpack_compose" -> Color(0xFF2B7FFF)
            "dsa" -> Color(0xFFC56D00)
            "behavioral", "hr" -> Color(0xFF248A4A)
            else -> Color(0xFF6B4EFF)
        }
    }

    private fun PracticeCategory.recommendationProgressColor(): Color {
        return when (id) {
            "jetpack_compose" -> Color(0xFFFFB547)
            "behavioral", "hr" -> Color(0xFF28C76F)
            "dsa" -> Color(0xFFFF8A3D)
            else -> Color(0xFF6B4EFF)
        }
    }

}