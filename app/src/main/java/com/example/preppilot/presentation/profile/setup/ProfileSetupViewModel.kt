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

    fun onChooseFileClick() {
        updateForm {
            it.copy(selectedResumeFileName = "resume.pdf")
        }
        clearMessages()
    }

    fun updateFullName(value: String) {
        updateForm { it.copy(fullName = value) }
    }

    fun updateBranch(value: String) {
        updateForm { it.copy(branch = value) }
    }

    fun updateGraduationYear(value: String) {
        updateForm { it.copy(graduationYear = value) }
    }

    fun updateHighestQualification(value: String) {
        updateForm { it.copy(highestQualification = value) }
    }


    fun toggleTechnicalSkill(skill: String) {
        updateForm { form ->
            form.copy(
                technicalSkills = form.technicalSkills.toggleItem(skill)
            )
        }
    }

    fun toggleSoftSkill(skill: String) {
        updateForm { form ->
            form.copy(
                softSkills = form.softSkills.toggleItem(skill)
            )
        }
    }

    fun updateTargetRole(value: String) {
        updateForm { it.copy(targetRole = value) }
    }

    fun updatePreferredDomain(value: String) {
        updateForm { it.copy(preferredDomain = value) }
    }

    fun togglePreferredCompany(company: String){
        updateForm {form ->
            form.copy(
                preferredCompanies = form.preferredCompanies.toggleItem(company)
            )
        }
    }

    fun updateResumeText(value: String) {
        updateForm { it.copy(resumeText = value) }
    }

    fun addOrUpdateProjectExperience(projectExperience: ProjectExperienceForm){
        updateForm { form ->
            val existingIndex = form.projectExperiences.indexOfFirst {
                it.id == projectExperience.id
            }
            val updatedItems = if (existingIndex >= 0){
                form.projectExperiences.map {
                    if (it.id == projectExperience.id) projectExperience else it
                }
            } else {
                form.projectExperiences + projectExperience
            }
            form.copy(projectExperiences = updatedItems)
        }
    }

    fun removeProjectExperience(id: String){
        updateForm { form ->
            form.copy(
                projectExperiences = form.projectExperiences.filterNot { it.id == id }
            )
        }
    }
    fun analyzeResume(onAnalysisComplete: () -> Unit){
        val hasResume = _uiState.value.formState.selectedResumeFileName != null

        if (!hasResume){
            _uiState.update { it.copy(errorMessage = "Please choose a resume file before analyzing.") }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzingResume = true,
                    analysisProgress = 0.20f,
                    analysisMessage = "Extracting resume text...",
                    errorMessage = null,
                    successMessage = null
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

            applyExtractedProfileData(fakeExtractProfileData())

            _uiState.update {
                it.copy(
                    isAnalyzingResume = false,
                    analysisProgress = 1f,
                    analysisMessage = null,
                    successMessage = "Resume analyzed. Review and edit your profile details."
                )
            }
            onAnalysisComplete()

        }
    }


    private fun applyExtractedProfileData(formState: ProfileSetupFormState){
        _uiState.update { currentState ->
            currentState.copy(
                formState = currentState.formState.copy(
                    fullName = formState.fullName,
                    branch = formState.branch,
                    graduationYear = formState.graduationYear,
                    highestQualification = formState.highestQualification,
                    technicalSkills = formState.technicalSkills,
                    softSkills = formState.softSkills,
                    targetRole = formState.targetRole,
                    preferredDomain = formState.preferredDomain,
                    preferredCompanies = formState.preferredCompanies,
                    resumeText = formState.resumeText,
                    projectExperiences = formState.projectExperiences
                )
            )
        }
    }


    private fun updateForm(transform: (ProfileSetupFormState) -> ProfileSetupFormState){
        _uiState.update { state ->
            state.copy(formState = transform(state.formState))
        }
    }

    private fun clearMessages(){
        _uiState.update {
            it.copy(errorMessage = null, successMessage = null)
        }
    }


    private fun List<String>.toggleItem(item: String): List<String>{
        return if (contains(item)){
            filterNot { it == item }
        } else {
            this + item
        }
    }

    private fun fakeExtractProfileData(): ProfileSetupFormState {
        return ProfileSetupFormState(
            fullName = "Arjun Sharma",
            branch = "Computer Science Engineering",
            graduationYear = "2027",
            highestQualification = "B.Tech",
            technicalSkills = listOf(
                "Data Structures",
                "Algorithms",
                "System Design",
                "OOPS",
                "Android",
                "Jetpack Compose"
            ),
            softSkills = listOf(
                "Problem Solving",
                "Communication"
            ),
            targetRole = "Android Developer",
            preferredDomain = "Mobile App Development",
            preferredCompanies = listOf("Google", "Microsoft"),
            resumeText = "Experienced Android learner building PrepPilot, an AI-powered interview preparation app using Kotlin, Jetpack Compose, Firebase, and Gemini API.",
            projectExperiences = listOf(
                ProjectExperienceForm(
                    id = "project_preppilot",
                    type = ProjectExperienceType.Project,
                    title = "PrepPilot",
                    organization = "Personal Project",
                    roleOrTechStack = "Kotlin, Jetpack Compose, Firebase, Gemini API",
                    startDate = "Jun 2026",
                    endDate = "Present",
                    description = "AI interview preparation app with mock interviews, profile setup, resume analysis, and personalized feedback.",
                    achievements = "Designed multi-step onboarding, authentication, and profile setup UI with clean architecture."
                )
            )
        )
    }
}