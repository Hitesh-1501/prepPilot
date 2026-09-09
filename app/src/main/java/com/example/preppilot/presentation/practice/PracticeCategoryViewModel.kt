package com.example.preppilot.presentation.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticeTopic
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
    private val getPracticeTopics: GetPracticeTopicsUseCase
): ViewModel() {

    private val categoryId = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeCategoryOverview.CATEGORY_ID_ARG]
    )
    private val categoryTitle = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeCategoryOverview.CATEGORY_TITLE_ARG]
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

            getPracticeTopics(categoryId as String)
                .onSuccess { topics ->
                    _uiState.value = PracticeCategoryUiState.Content(
                        categoryTitle = categoryTitle as String,
                        topics = topics.map { it.toUiModel() }
                    )
                }
                .onFailure { error ->
                    _uiState.value = PracticeCategoryUiState.Error(
                        error.message ?: "Unable to load practice topics."
                    )
                }
        }
    }

    fun selectDifficulty(filter: PracticeTopicDifficultyFilter){
        _uiState.update { state ->
            if (state is PracticeCategoryUiState.Content){
                state.copy(selectedDifficulty = filter)
            } else {
                state
            }
        }
    }

    fun getSmartPracticeTopic(): PracticeTopicUi? {
        val content = _uiState.value as? PracticeCategoryUiState.Content ?: return null

        return content.topics
            .filter { it.completedQuestionCount < it.questionCount }
            .minByOrNull { it.progressPercent }
            ?: content.topics.minByOrNull { it.progressPercent }
    }

    private fun PracticeTopic.toUiModel(): PracticeTopicUi {
        return PracticeTopicUi(
            id = id,
            title = title,
            description = description,
            difficulty = when (difficulty) {
                PracticeDifficulty.Beginner -> PracticeTopicDifficultyFilter.Beginner
                PracticeDifficulty.Intermediate -> PracticeTopicDifficultyFilter.Intermediate
                PracticeDifficulty.Advanced -> PracticeTopicDifficultyFilter.Advanced
            },
            questionCount = questionCount,
            completedQuestionCount = completedQuestionCount,
            estimatedMinutes = estimatedMinutes
        )
    }
}