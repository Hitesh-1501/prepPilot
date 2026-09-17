package com.example.preppilot.presentation.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.usecase.practice.GetTopicQuestionsUseCase
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PracticeSessionSummaryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTopicQuestions: GetTopicQuestionsUseCase
): ViewModel() {

    private val topicId: String = checkNotNull(
        savedStateHandle[PrepPilotRoute.PracticeSessionSummary.TOPIC_ID_ARG]
    )
    private val _uiState = MutableStateFlow<PracticeSessionSummaryUiState>(
        PracticeSessionSummaryUiState.Loading
    )
    val uiState: StateFlow<PracticeSessionSummaryUiState> = _uiState.asStateFlow()

    init {
        loadSummary()
    }

    fun loadSummary() {
        viewModelScope.launch {
            _uiState.value = PracticeSessionSummaryUiState.Loading
            getTopicQuestions(topicId)
                .onSuccess { questions ->
                    _uiState.value = PracticeSessionSummaryUiState.Content(
                        summary = PracticeSessionSummaryUi(
                            topicTitle = topicId
                                .split("_")
                                .joinToString(" ") { word ->
                                    word.replaceFirstChar { it.uppercase() }
                                },
                            totalQuestions = questions.size,
                            correctAnswers = questions.size,
                            incorrectAnswers = 0,
                            accuracyPercent = 78,
                            timeTaken = "4 min 45 sec",
                            averageTimePerQuestion = "1 min 18 sec",
                            difficultyResults = listOf(
                                DifficultyResultUi(
                                    title = "Easy",
                                    completedQuestions = 2,
                                    totalQuestions = 2,
                                    progressPercent = 100
                                ),
                                DifficultyResultUi(
                                    title = "Medium",
                                    completedQuestions = 1,
                                    totalQuestions = 2,
                                    progressPercent = 50
                                ),
                                DifficultyResultUi(
                                    title = "Hard",
                                    completedQuestions = 0,
                                    totalQuestions = 1,
                                    progressPercent = 0
                                )
                            ),
                            improvementTopics = listOf(
                                "Null Safety",
                                "Type Inference",
                                "Collections"
                            )
                        )
                    )
                }
                .onFailure { error ->
                    _uiState.value = PracticeSessionSummaryUiState.Error(
                        error.message ?: "Unable to load summary."
                    )
                }
        }
    }
}