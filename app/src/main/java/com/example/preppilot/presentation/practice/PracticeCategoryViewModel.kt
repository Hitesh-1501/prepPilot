package com.example.preppilot.presentation.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.practice.AiPracticeTopic
import com.example.preppilot.domain.model.practice.PracticeCategory
import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticePriority
import com.example.preppilot.domain.model.practice.PracticeTopic
import com.example.preppilot.domain.usecase.practice.GetAiPracticeTopicsUseCase
import com.example.preppilot.domain.usecase.practice.GetPracticeTopicsUseCase
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PracticeCategoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPracticeTopics: GetPracticeTopicsUseCase,
    private val getAiPracticeTopics: GetAiPracticeTopicsUseCase
) : ViewModel() {

    private val categoryId = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeCategoryOverview.CATEGORY_ID_ARG]
    ) as String

    private val categoryTitle = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeCategoryOverview.CATEGORY_TITLE_ARG]
    ) as String

    private val categoryDescription = savedStateHandle[
        PrepPilotRoute.PracticeCategoryOverview.CATEGORY_DESCRIPTION_ARG
    ] as? String ?: ""

    private val recommendationReason = savedStateHandle[
        PrepPilotRoute.PracticeCategoryOverview.RECOMMENDATION_REASON_ARG
    ] as? String ?: ""

    private val isAiRecommendation = savedStateHandle[
        PrepPilotRoute.PracticeCategoryOverview.IS_AI_RECOMMENDATION_ARG
    ] as? Boolean ?: false

    private val recommendationPriority = (
            savedStateHandle[PrepPilotRoute.PracticeCategoryOverview.PRIORITY_ARG]
                    as? String
            ).toPracticePriority()

    private val recommendation = PracticeCategory(
        id = categoryId,
        title = categoryTitle,
        description = categoryDescription,
        priority = recommendationPriority,
        isAiRecommendation = isAiRecommendation,
        recommendationReason = recommendationReason
    )

    private val _uiState = MutableStateFlow<PracticeCategoryUiState>(
        PracticeCategoryUiState.Loading
    )
    val uiState: StateFlow<PracticeCategoryUiState> = _uiState.asStateFlow()

    init {
        loadTopics()
    }

    fun loadTopics() {
        viewModelScope.launch {
            _uiState.value = PracticeCategoryUiState.Loading

            if (isAiRecommendation) {
                loadAiRecommendationTopics()
            } else {
                loadStaticCategoryTopics()
            }
        }
    }

    private suspend fun loadAiRecommendationTopics() {
        getAiPracticeTopics(recommendation)
            .onSuccess { bundle ->
                _uiState.value = PracticeCategoryUiState.Content(
                    categoryTitle = bundle.recommendationTitle.ifBlank { categoryTitle },
                    recommendationDescription = bundle.recommendationDescription,
                    recommendationReason = bundle.recommendationReason,
                    topics = bundle.topics.map { topic -> topic.toUiModel() }
                )
            }
            .onFailure { error ->
                _uiState.value = PracticeCategoryUiState.Error(
                    error.message ?: "Unable to generate practice topics."
                )
            }
    }

    private suspend fun loadStaticCategoryTopics() {
        getPracticeTopics(categoryId)
            .onSuccess { topics ->
                _uiState.value = PracticeCategoryUiState.Content(
                    categoryTitle = categoryTitle,
                    recommendationDescription = categoryDescription,
                    recommendationReason = recommendationReason,
                    topics = topics.map { topic -> topic.toUiModel() }
                )
            }
            .onFailure { error ->
                _uiState.value = PracticeCategoryUiState.Error(
                    error.message ?: "Unable to load practice topics."
                )
            }
    }

    fun selectDifficulty(filter: PracticeTopicDifficultyFilter) {
        _uiState.update { state ->
            if (state is PracticeCategoryUiState.Content) {
                state.copy(selectedDifficulty = filter)
            } else {
                state
            }
        }
    }

    fun getSmartPracticeTopic(): PracticeTopicUi? {
        val content = _uiState.value as? PracticeCategoryUiState.Content ?: return null

        return content.topics
            .filter { topic -> topic.completedQuestionCount < topic.questionCount }
            .minByOrNull { topic -> topic.progressPercent }
            ?: content.topics.minByOrNull { topic -> topic.progressPercent }
    }

    private fun PracticeTopic.toUiModel(): PracticeTopicUi {
        return PracticeTopicUi(
            id = id,
            title = title,
            description = description,
            difficulty = difficulty.toUiDifficulty(),
            questionCount = questionCount,
            completedQuestionCount = completedQuestionCount,
            estimatedMinutes = estimatedMinutes,
            accuracyPercent = 0
        )
    }

    private fun AiPracticeTopic.toUiModel(): PracticeTopicUi {
        return PracticeTopicUi(
            id = id,
            title = title,
            description = description,
            difficulty = difficulty.toUiDifficulty(),
            questionCount = questionCount,
            completedQuestionCount = completedQuestionCount,
            estimatedMinutes = estimatedMinutes,
            accuracyPercent = accuracyPercent
        )
    }

    private fun PracticeDifficulty.toUiDifficulty(): PracticeTopicDifficultyFilter {
        return when (this) {
            PracticeDifficulty.Beginner -> PracticeTopicDifficultyFilter.Beginner
            PracticeDifficulty.Intermediate -> PracticeTopicDifficultyFilter.Intermediate
            PracticeDifficulty.Advanced -> PracticeTopicDifficultyFilter.Advanced
        }
    }

    private fun String?.toPracticePriority(): PracticePriority {
        return when (this) {
            PracticePriority.High.name -> PracticePriority.High
            PracticePriority.Low.name -> PracticePriority.Low
            else -> PracticePriority.Medium
        }
    }
}