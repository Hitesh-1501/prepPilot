package com.example.preppilot.presentation.practice

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.R
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.usecase.practice.GetExplorePracticeCategoriesUseCase
import com.example.preppilot.domain.usecase.practice.GetRecommendedPracticeUseCase
import com.example.preppilot.presentation.theme.PrepPilotPalette
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.preppilot.domain.model.practice.PracticePriority as DomainPracticePriority
import com.example.preppilot.domain.usecase.practice.GetCachedPracticeRecommendationsUseCase

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val getRecommendedPractice: GetRecommendedPracticeUseCase,
    private val getExplorePracticeCategories: GetExplorePracticeCategoriesUseCase,
    private val getCachedPracticeRecommendations: GetCachedPracticeRecommendationsUseCase,
): ViewModel() {
    private val _uiState = MutableStateFlow<PracticeUiState>(PracticeUiState.Content())
    val uiState: StateFlow<PracticeUiState> = _uiState.asStateFlow()

    init {
        loadPracticeHome()
    }

    fun loadPracticeHome() {
        viewModelScope.launch {
            val exploreResult = getExplorePracticeCategories()

            val practiceModes = exploreResult.getOrElse { exception ->
                _uiState.value = PracticeUiState.Error(
                    exception.message ?: "Unable to load practice topics."
                )
                return@launch
            }
                .filterNot { it.id == "hr" }
                .map { it.toPracticeModeUi() }

            _uiState.value = PracticeUiState.Content(
                practiceModes = practiceModes
            )

            val cachedRecommendations = getCachedPracticeRecommendations()
                .getOrNull()

            if (!cachedRecommendations.isNullOrEmpty()) {
                _uiState.update { state ->
                    (state as? PracticeUiState.Content)?.copy(
                        recommendations = cachedRecommendations.map {
                            it.toRecommendationUi()
                        },
                        isGeneratingRecommendations = false
                    ) ?: state
                }
                return@launch
            }

            _uiState.update { state ->
                (state as? PracticeUiState.Content)?.copy(
                    isGeneratingRecommendations = true
                ) ?: state
            }

            val recommendations = getRecommendedPractice()
                .getOrDefault(emptyList())
                .map { it.toRecommendationUi() }

            _uiState.update { state ->
                (state as? PracticeUiState.Content)?.copy(
                    recommendations = recommendations,
                    isGeneratingRecommendations = false
                ) ?: state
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
            iconRes = recommendationIconRes(),
            logoBackgroundColor = recommendationBackgroundColor(),
            logoContentColor = recommendationContentColor(),
            progressColor = recommendationProgressColor(),
            isAiRecommendation = isAiRecommendation,
            recommendationReason = recommendationReason
        )
    }


    private fun PracticeCategory.toPracticeModeUi(): PracticeModeUi {
        return PracticeModeUi(
            id = id,
            title = title,
            icon = when (id) {
                "dsa" -> Icons.Rounded.DataObject
                "system_design" -> Icons.Rounded.AccountTree
                "os" -> Icons.Rounded.Memory
                "database" -> Icons.Rounded.Storage
                "networking" -> Icons.Rounded.Hub
                "oops" -> Icons.Rounded.Widgets
                "git" -> Icons.Rounded.CallSplit
                "behavioral" -> Icons.Rounded.Forum
                else -> Icons.Rounded.Category
            },
            accentColor = recommendationProgressColor()
        )
    }

    private fun PracticeCategory.recommendationIconRes(): Int? {
        return when (id) {
            "kotlin" -> R.drawable.ic_practice_kotlin
            "android" -> R.drawable.ic_practice_android
            "jetpack_compose" -> R.drawable.ic_practice_compose
            else -> null
        }
    }

    private fun PracticeCategory.recommendationBackgroundColor(): Color {
        return when (id) {
            "kotlin" -> PrepPilotPalette.KotlinIconContainer
            "android" -> PrepPilotPalette.AndroidIconContainer
            "jetpack_compose" -> PrepPilotPalette.ComposeIconContainer
            "dsa" -> PrepPilotPalette.DsaIconContainer
            "behavioral" -> PrepPilotPalette.BehavioralIconContainer
            else -> PrepPilotPalette.DefaultIconContainer
        }
    }

    private fun PracticeCategory.recommendationContentColor(): Color {
        return when (id) {
            "kotlin" -> PrepPilotPalette.KotlinIconContent
            "android" -> PrepPilotPalette.AndroidIconContent
            "jetpack_compose" -> PrepPilotPalette.ComposeIconContent
            "dsa" -> PrepPilotPalette.DsaIconContent
            "behavioral" -> PrepPilotPalette.BehavioralIconContent
            else -> PrepPilotPalette.Purple
        }
    }

    private fun PracticeCategory.recommendationProgressColor(): Color {
        return when (id) {
            "jetpack_compose" -> PrepPilotPalette.Amber
            "behavioral" -> PrepPilotPalette.Green
            "dsa" -> PrepPilotPalette.Orange
            else -> PrepPilotPalette.Purple
        }
    }
}