package com.example.preppilot.presentation.profile.setup

data class ProfileSetupUiState(
   val formState: ProfileSetupFormState = ProfileSetupFormState(),
   val isAnalyzingResume: Boolean = false,
   val analysisProgress: Float = 0f,
   val analysisMessage: String? = null,
   val errorMessage: String? = null,
   val successMessage: String? = null
)

