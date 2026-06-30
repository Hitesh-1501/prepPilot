package com.example.preppilot.presentation.profile.setup

data class ProfileSetupUiState(
    val selectedMethod: ProfileSetupMethod? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

enum class ProfileSetupMethod{
    UploadResume,
    EnterManually
}