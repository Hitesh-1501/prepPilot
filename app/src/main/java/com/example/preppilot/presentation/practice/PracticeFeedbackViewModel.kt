package com.example.preppilot.presentation.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.practice.PracticeQuestion
import com.example.preppilot.domain.usecase.practice.GetTopicQuestionsUseCase
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PracticeFeedbackViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTopicQuestions: GetTopicQuestionsUseCase
) : ViewModel() {

    private val topicId: String = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeAnswerFeedback.TOPIC_ID_ARG]
    )

    private val questionId: String = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeAnswerFeedback.QUESTION_ID_ARG]
    )

    private val _uiState = MutableStateFlow<PracticeFeedbackUiState>(
        PracticeFeedbackUiState.Loading
    )
    val uiState: StateFlow<PracticeFeedbackUiState> = _uiState.asStateFlow()

    init {
        loadFeedback()
    }

    fun loadFeedback() {
        viewModelScope.launch {
            _uiState.value = PracticeFeedbackUiState.Loading

            getTopicQuestions(topicId)
                .onSuccess { questions ->
                    val questionIndex = questions.indexOfFirst { it.id == questionId }

                    if (questionIndex == -1) {
                        _uiState.value = PracticeFeedbackUiState.Error(
                            "Feedback for this question is unavailable."
                        )
                        return@onSuccess
                    }

                    _uiState.value = PracticeFeedbackUiState.Content(
                        feedback = questions[questionIndex].toTemporaryFeedback(
                            questionNumber = questionIndex + 1,
                            totalQuestions = questions.size,
                            nextQuestionId = questions.getOrNull(questionIndex + 1)?.id
                        )
                    )
                }
                .onFailure { error ->
                    _uiState.value = PracticeFeedbackUiState.Error(
                        error.message ?: "Unable to load feedback."
                    )
                }
        }
    }

    private fun PracticeQuestion.toTemporaryFeedback(
        questionNumber: Int,
        totalQuestions: Int,
        nextQuestionId: String?
    ): PracticeFeedbackUi {
        val selectedAnswer = options.getOrNull(1) ?: expectedAnswer

        return PracticeFeedbackUi(
            topicId = topicId,
            nextQuestionId = nextQuestionId,
            questionNumber = questionNumber,
            totalQuestions = totalQuestions,
            isCorrect = true,
            selectedAnswer = selectedAnswer,
            explanation = expectedAnswer,
            keyTakeaway = "Start with the core concept, then clearly explain the important difference.",
            incorrectOptions = options.filter { it != selectedAnswer }
        )
    }
}
