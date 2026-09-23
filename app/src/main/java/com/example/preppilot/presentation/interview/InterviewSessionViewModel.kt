package com.example.preppilot.presentation.interview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.presentation.navigation.PrepPilotRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class InterviewSessionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val interviewType = savedStateHandle.enumArgument(
        PrepPilotRoute.InterviewLive.INTERVIEW_TYPE_ARG,
        InterviewType.Hr
    )

    private val targetRole = savedStateHandle.get<String>(
        PrepPilotRoute.InterviewLive.TARGET_ROLE_ARG
    ).orEmpty()

    private val answerMode = savedStateHandle.enumArgument(
        PrepPilotRoute.InterviewLive.ANSWER_MODE_ARG,
        InterviewAnswerMode.Text
    )

    private val totalQuestions = savedStateHandle.get<Int>(
        PrepPilotRoute.InterviewLive.QUESTION_COUNT_ARG
    ) ?: 10

    private val durationMinutes = savedStateHandle.get<Int>(
        PrepPilotRoute.InterviewLive.DURATION_ARG
    ) ?: 15

    private val _uiState = MutableStateFlow(
        InterviewSessionUiState(
            interviewType = interviewType,
            targetJobRole = targetRole,
            answerMode = answerMode,
            totalQuestions = totalQuestions,
            questions = sampleQuestions(
                type = interviewType,
                role = targetRole,
                questionCount = totalQuestions
            ),
            remainingSeconds = durationMinutes * 60
        )
    )
    val uiState: StateFlow<InterviewSessionUiState> = _uiState.asStateFlow()

    init {
        startTimer()
    }

    fun updateTextAnswer(answer: String) {
        saveAnswer(answer)
    }

    fun saveVoiceAnswer() {
        saveAnswer("Voice answer recorded")
    }

    fun saveCallingAnswer() {
        saveAnswer("Calling answer recorded")
    }

    fun previousQuestion() {
        if (_uiState.value.isFirstQuestion) return

        _uiState.value = _uiState.value.copy(
            currentQuestionIndex = _uiState.value.currentQuestionIndex - 1
        )
    }


    fun nextQuestion(): Boolean {
        if (
            _uiState.value.answerMode == InterviewAnswerMode.Text &&
            _uiState.value.currentAnswer.isBlank()
        ) {
            return false
        }

        if (_uiState.value.isLastQuestion) return true

        _uiState.value = _uiState.value.copy(
            currentQuestionIndex = _uiState.value.currentQuestionIndex + 1
        )
        return false
    }

    private fun saveAnswer(answer: String) {
        _uiState.value = _uiState.value.copy(
            answers = _uiState.value.answers + (
                    _uiState.value.currentQuestionIndex to answer
                    )
        )
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (_uiState.value.remainingSeconds > 0) {
                delay(1_000.milliseconds)
                _uiState.value = _uiState.value.copy(
                    remainingSeconds = _uiState.value.remainingSeconds - 1
                )
            }
        }
    }

    private inline fun <reified T : Enum<T>> SavedStateHandle.enumArgument(
        key: String,
        defaultValue: T
    ): T {
        val value = get<String>(key).orEmpty()
        return enumValues<T>().firstOrNull { it.name == value } ?: defaultValue
    }

    private fun sampleQuestions(
        type: InterviewType,
        role: String,
        questionCount: Int
    ): List<String> {
        val roleName = role.ifBlank { "your target role" }

        val baseQuestions = when (type) {
            InterviewType.Hr -> listOf(
                "Can you tell me about a challenging situation you faced and how you handled it?",
                "How do you work effectively in a team with different opinions?",
                "What is one professional strength you are most proud of?",
                "How do you handle constructive feedback from a manager?",
                "Describe a time when you had to manage multiple priorities."
            )

            InterviewType.Technical -> listOf(
                "Explain an important concept you use as a $roleName.",
                "How would you approach debugging a difficult production issue?",
                "What trade-offs would you consider before choosing an architecture?",
                "How do you ensure your code is maintainable and testable?",
                "Describe a technical problem you solved recently."
            )

            InterviewType.ResumeBased -> listOf(
                "Tell me about a project from your resume that you are proud of.",
                "What was your specific contribution to that project?",
                "Which technical challenge did you face and how did you solve it?",
                "What would you improve if you built that project again?",
                "How did this project prepare you for a $roleName role?"
            )

            InterviewType.MixedMock -> listOf(
                "Tell me about yourself and why you are interested in $roleName.",
                "Describe a challenging technical problem you solved.",
                "How do you collaborate with teammates during a disagreement?",
                "What is one technology you want to improve in and why?",
                "How would you approach your first 30 days in this role?"
            )
        }

        return List(questionCount) { index ->
            baseQuestions[index % baseQuestions.size]
        }
    }
}