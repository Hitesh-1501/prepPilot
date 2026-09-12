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
class QuestionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTopicQuestions: GetTopicQuestionsUseCase
) : ViewModel() {

    private val topicId: String = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeQuestionDetail.TOPIC_ID_ARG]
    )

    private val questionId: String = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeQuestionDetail.QUESTION_ID_ARG]
    )

    private val _uiState = MutableStateFlow<QuestionDetailUiState>(
        QuestionDetailUiState.Loading
    )
    val uiState: StateFlow<QuestionDetailUiState> = _uiState.asStateFlow()

    init {
        loadQuestion()
    }

    fun loadQuestion() {
        viewModelScope.launch {
            _uiState.value = QuestionDetailUiState.Loading

            getTopicQuestions(topicId)
                .onSuccess { questions ->
                    val questionIndex = questions.indexOfFirst { it.id == questionId }

                    if (questionIndex == -1) {
                        _uiState.value = QuestionDetailUiState.Error(
                            "This question is no longer available."
                        )
                        return@onSuccess
                    }

                    _uiState.value = QuestionDetailUiState.Content(
                        question = questions[questionIndex].toUiModel(
                            number = questionIndex + 1,
                            totalQuestions = questions.size
                        )
                    )
                }
                .onFailure { error ->
                    _uiState.value = QuestionDetailUiState.Error(
                        error.message ?: "Unable to load this question."
                    )
                }
        }
    }


    fun submitAnswer() {
        _uiState.update { state ->
            if (
                state is QuestionDetailUiState.Content &&
                state.canSubmit &&
                state.submissionState == AnswerSubmissionState.Idle
            ) {
                state.copy(submissionState = AnswerSubmissionState.Submitted)
            } else {
                state
            }
        }
    }

    fun clearSubmissionState() {
        _uiState.update { state ->
            if (state is QuestionDetailUiState.Content) {
                state.copy(
                    submissionState = AnswerSubmissionState.Idle
                )
            } else {
                state
            }
        }
    }

    fun updateAnswer(answer: String) {
        _uiState.update { state ->
            if (state is QuestionDetailUiState.Content) {
                state.copy(answer = answer)
            } else {
                state
            }
        }
    }

    private fun PracticeQuestion.toUiModel(
        number: Int,
        totalQuestions: Int
    ): PracticeQuestionDetailUi {
        return PracticeQuestionDetailUi(
            id = id,
            topicId = topicId,
            categoryId = categoryId,
            number = number,
            totalQuestions = totalQuestions,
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
            },
            options = options
        )
    }
}