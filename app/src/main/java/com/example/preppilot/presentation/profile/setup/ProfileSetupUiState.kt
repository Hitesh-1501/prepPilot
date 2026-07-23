package com.example.preppilot.presentation.profile.setup

data class ProfileSetupUiState(
   val formState: ProfileSetupFormState = ProfileSetupFormState(),
   val basicInfoValidationErrors: BasicInfoValidationErrors = BasicInfoValidationErrors(),
   val skillsError: String? = null,
   val targetRoleError: String? = null,
   val resumeDetailsError: String? = null,
   val isAnalyzingResume: Boolean = false,
   val analysisProgress: Float = 0f,
   val analysisMessage: String? = null,
   val isLoadingSavedProfile: Boolean = false,
   val savedProfileCreatedAt: Long? = null,
   val isSavingProfile: Boolean = false,
   val isProfileSaved: Boolean = false,
   val errorMessage: String? = null,
   val successMessage: String? = null
)

data class BasicInfoValidationErrors(
   val fullName: String? = null,
   val branch: String? = null,
   val graduationYear: String? = null,
   val highestQualification: String? = null
) {
   val hasErrors: Boolean
      get() = fullName != null ||
              branch != null ||
              graduationYear != null ||
              highestQualification != null
}
