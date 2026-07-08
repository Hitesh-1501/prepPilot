package com.example.preppilot.presentation.profile.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(): ViewModel() {
    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()


    fun onChooseFileClick(){
        _uiState.update {
            it.copy(
                selectedResumeFileName = "resume.pdf",
                errorMessage = null
            )
        }
    }


    fun analyzeResume(onAnalysisCompleted: () -> Unit) {
        val hasResume = _uiState.value.selectedResumeFileName !== null

        if (!hasResume){
            _uiState.update {
                it.copy(errorMessage = "Please choose a resume file before analyzing.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzingResume = true,
                    analysisProgress = 0.20f,
                    analysisMessage = "Extracting resume text...",
                    errorMessage = null
                )
            }
            delay(550)

            _uiState.update {
                it.copy(
                    analysisProgress = 0.48f,
                    analysisMessage = "Finding skills and experience..."
                )
            }
            delay(550)

            _uiState.update {
                it.copy(
                    analysisProgress = 0.76f,
                    analysisMessage = "Preparing your profile..."
                )
            }
            delay(550)

            _uiState.update {
                it.copy(
                    isAnalyzingResume = false,
                    analysisProgress = 1f,
                    analysisMessage = null
                )
            }
            onAnalysisCompleted()
        }
    }
}