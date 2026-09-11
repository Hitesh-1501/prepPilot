package com.example.preppilot.presentation.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.practice.PracticeDifficulty
import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.model.practice.PracticeQuestionType
import com.example.preppilot.domain.usecase.practice.GetTopicQuestionsUseCase
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TopicQuestionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTopicQuestions: GetTopicQuestionsUseCase
): ViewModel() {

    private val topicId = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeTopicQuestions.TOPIC_ID_ARG]
    )
    private val topicTitle = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeTopicQuestions.TOPIC_TITLE_ARG]
    )
    private val _uiState = MutableStateFlow<TopicQuestionsUiState>(
        TopicQuestionsUiState.Loading
    )
    val uiState: StateFlow<TopicQuestionsUiState> = _uiState.asStateFlow()


    init {
        loadQuestions()
    }

    fun loadQuestions() {
        viewModelScope.launch {
            _uiState.value = TopicQuestionsUiState.Loading
            getTopicQuestions(topicId as String)
                .onSuccess { questions ->
                    _uiState.value = TopicQuestionsUiState.Content(
                        topicId = topicId,
                        topicTitle = topicTitle.toString(),
                        questions = questions.mapIndexed { index, question ->
                            question.toUiModel(index + 1)
                        }
                    )
                }
                .onFailure { error ->
                    _uiState.value = TopicQuestionsUiState.Error(
                        error.message ?: "Unable to load questions."
                    )
                }

        }
    }

    fun selectFilter(filter: QuestionListFilter) {
        _uiState.update { state ->
            if (state is TopicQuestionsUiState.Content) {
                state.copy(selectedFilter = filter)
            } else {
                state
            }
        }
    }

    private fun PracticeQuestion.toUiModel(number: Int): PracticeQuestionUi {
        return PracticeQuestionUi(
            id = id,
            topicId = topicId,
            categoryId = categoryId,
            number = number,
            question = question,
            difficulty = when (difficulty) {
                PracticeDifficulty.Beginner -> PracticeTopicDifficultyFilter.Beginner
                PracticeDifficulty.Intermediate -> PracticeTopicDifficultyFilter.Intermediate
                PracticeDifficulty.Advanced -> PracticeTopicDifficultyFilter.Advanced
            },
            typeLabel = when (questionType) {
                PracticeQuestionType.MultipleChoice -> "Multiple choice"
                PracticeQuestionType.Text -> "Written answer"
                PracticeQuestionType.Coding -> "Coding"
                PracticeQuestionType.ScenarioBased -> "Scenario"
            }
        )
    }
}

