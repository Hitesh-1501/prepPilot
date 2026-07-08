package com.example.preppilot.presentation.profile.setup

data class ProfileSetupUiState(
   val selectedResumeFileName: String? = null,
   val isAnalyzingResume: Boolean = false,
   val analysisProgress: Float = 0f,
   val analysisMessage: String? = null,
   val errorMessage: String? = null
)

