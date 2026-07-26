package com.example.preppilot.presentation.profile.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.preppilot.domain.model.resume.ResumeExtraction
import com.example.preppilot.domain.repository.auth.AuthRepository
import com.example.preppilot.domain.repository.resume.ResumeFilePayload
import com.example.preppilot.domain.usecase.profile.GetProfileUseCase
import com.example.preppilot.domain.usecase.profile.SaveProfileUseCase
import com.example.preppilot.domain.usecase.resume.ExtractResumeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ProfileSetupViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val saveProfileUseCase: SaveProfileUseCase,
    private val extractResumeUseCase: ExtractResumeUseCase
): ViewModel() {
    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()

    init {
        loadSavedProfile()
    }
    private fun loadSavedProfile() {
        val userId = authRepository.currentUserId

        if (userId.isNullOrBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSavedProfile = true, errorMessage = null) }

            getProfileUseCase(userId).fold(
                onSuccess = { savedProfile ->
                    _uiState.update { currentState ->
                        if (savedProfile == null) {
                            currentState.copy(isLoadingSavedProfile = false)
                        } else {
                            currentState.copy(
                                formState = savedProfile.toProfileSetupFormState(),
                                savedProfileCreatedAt = savedProfile.createdAt.takeIf { it > 0L },
                                isLoadingSavedProfile = false
                            )
                        }
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoadingSavedProfile = false,
                            errorMessage = exception.toProfileSetupMessage()
                        )
                    }
                }
            )
        }
    }

    fun updateFullName(value: String) {
        updateForm { it.copy(fullName = value) }
        clearBasicInfoError { it.copy(fullName = null) }
    }

    fun updateBranch(value: String) {
        updateForm { it.copy(branch = value) }
        clearBasicInfoError { it.copy(branch = null) }
    }

    fun updateGraduationYear(value: String) {
        updateForm { it.copy(graduationYear = value) }
        clearBasicInfoError { it.copy(graduationYear = null) }
    }

    fun updateHighestQualification(value: String) {
        updateForm { it.copy(highestQualification = value) }
        clearBasicInfoError { it.copy(highestQualification = null) }
    }


    fun toggleTechnicalSkill(skill: String) {
        updateForm { form ->
            form.copy(
                technicalSkills = form.technicalSkills.toggleItem(skill)
            )
        }
        clearSkillsError()
    }

    fun toggleSoftSkill(skill: String) {
        updateForm { form ->
            form.copy(
                softSkills = form.softSkills.toggleItem(skill)
            )
        }
        clearSkillsError()
    }

    fun updateTargetRole(value: String) {
        updateForm { it.copy(targetRole = value) }
        clearTargetRoleError()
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
        clearResumeDetailsError()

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
    fun analyzeResume(
        resumeFilePayload: ResumeFilePayload,
        onAnalysisComplete: () -> Unit
    ){
        if (_uiState.value.isAnalyzingResume) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isAnalyzingResume = true,
                    analysisProgress = 0.20f,
                    analysisMessage = "PrepPilot is reading your resume...",
                    errorMessage = null,
                    successMessage = null
                )
            }
            _uiState.update {
                it.copy(
                    analysisProgress = 0.52f,
                    analysisMessage = "Gemini is extracting your profile details..."
                )
            }
            extractResumeUseCase(resumeFilePayload).fold(
                onSuccess = { extraction ->
                    _uiState.update {
                        it.copy(
                            analysisProgress = 0.82f,
                            analysisMessage = "PrepPilot is pre-filling your manual screens..."
                        )
                    }
                    applyExtractedProfileData(extraction.toProfileSetupFormState())
                    _uiState.update {
                        it.copy(
                            isAnalyzingResume = false,
                            analysisProgress = 1f,
                            analysisMessage = null,
                            successMessage = "Resume analyzed. Review and save your profile details."
                        )
                    }
                    onAnalysisComplete()
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isAnalyzingResume = false,
                            analysisProgress = 0f,
                            analysisMessage = null,
                            errorMessage = exception.toProfileSetupMessage(),
                            successMessage = null
                        )
                    }
                }
            )
        }
    }


    private fun applyExtractedProfileData(extracted: ProfileSetupFormState) {
        _uiState.update { currentState ->
            val currentForm = currentState.formState
            currentState.copy(
                formState = currentForm.copy(
                    fullName = extracted.fullName.ifBlank { currentForm.fullName },
                    branch = extracted.branch.ifBlank { currentForm.branch },
                    graduationYear = extracted.graduationYear.ifBlank { currentForm.graduationYear },
                    highestQualification = extracted.highestQualification.ifBlank { currentForm.highestQualification },
                    technicalSkills = (currentForm.technicalSkills + extracted.technicalSkills).distinct(),
                    softSkills = (currentForm.softSkills + extracted.softSkills).distinct(),
                    targetRole = extracted.targetRole.ifBlank { currentForm.targetRole },
                    preferredDomain = extracted.preferredDomain.ifBlank { currentForm.preferredDomain },
                    preferredCompanies = (currentForm.preferredCompanies + extracted.preferredCompanies).distinct(),
                    resumeText = extracted.resumeText.ifBlank { currentForm.resumeText },
                    projectExperiences = mergeProjectExperiences(
                        current = currentForm.projectExperiences,
                        new = extracted.projectExperiences
                    )
                )
            )
        }
    }

    private fun mergeProjectExperiences(
        current: List<ProjectExperienceForm>,
        new: List<ProjectExperienceForm>
    ): List<ProjectExperienceForm> {
        // Simple merge: Avoid duplicates based on Title + Organization
        val currentKeys = current.map { "${it.title.lowercase()}|${it.organization.lowercase()}" }.toSet()
        val filteredNew = new.filter {
            "${it.title.lowercase()}|${it.organization.lowercase()}" !in currentKeys
        }
        return current + filteredNew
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

    private fun ResumeExtraction.toProfileSetupFormState(): ProfileSetupFormState {
        return ProfileSetupFormState(
            fullName = fullName,
            branch = branch,
            graduationYear = graduationYear,
            highestQualification = highestQualification,
            technicalSkills = technicalSkills,
            softSkills = softSkills,
            targetRole = targetRole,
            preferredDomain = preferredDomain,
            preferredCompanies = preferredCompanies,
            resumeText = rawSummary,
            projectExperiences = projects.mapIndexed { index, project ->
                ProjectExperienceForm(
                    id = project.id.ifBlank { "gemini_project_$index" },
                    type = ProjectExperienceType.Project,
                    title = project.title,
                    organization = project.organization,
                    roleOrTechStack = project.techStack,
                    startDate = project.startDate,
                    endDate = project.endDate,
                    description = project.description,
                    achievements = project.achievements
                )
            } + experiences.mapIndexed { index, experience ->
                ProjectExperienceForm(
                    id = experience.id.ifBlank { "gemini_experience_$index" },
                    type = ProjectExperienceType.Experience,
                    title = experience.jobTitle,
                    organization = experience.companyName,
                    roleOrTechStack = experience.responsibilities,
                    startDate = experience.startDate,
                    endDate = experience.endDate,
                    description = experience.description,
                    achievements = experience.achievements
                )
            }
        )
    }

    fun validateBasicInfo(): Boolean {
        val form = _uiState.value.formState
        val errors = BasicInfoValidationErrors(
            fullName = validateFullName(form.fullName),
            branch =  if (form.branch.isBlank())  "Please choose your branch." else null,
            graduationYear = if (form.graduationYear.isBlank()) "Please select your graduation year." else null,
            highestQualification = if (form.highestQualification.isBlank()) "Please select your highest qualification." else null
        )
        _uiState.update {
            it.copy(
                basicInfoValidationErrors = errors,
                errorMessage = if (errors.hasErrors) "Please complete all required fields." else null
            )
        }
        return !errors.hasErrors
    }

    private fun validateFullName(value: String): String? {
        val trimmed = value.trim()

        return when {
            trimmed.isBlank() -> "Please enter your full name."
            trimmed.length < 3 -> "Full name must be at least 3 characters."
            trimmed.any { it.isDigit() } -> "Full name should not contain numbers."
            else -> null
        }
    }


    private fun clearBasicInfoError(
        transform: (BasicInfoValidationErrors) -> BasicInfoValidationErrors
    ){
        _uiState.update { state ->
            state.copy(
                basicInfoValidationErrors =  transform(state.basicInfoValidationErrors),
                errorMessage = null
            )
        }
    }

    fun addCustomSkill(skill: String){
        val cleanSkill = skill.trim()
        if (cleanSkill.isBlank()) return

        updateForm { form ->
           val alreadyExists =
               form.technicalSkills.any {it.equals(cleanSkill, ignoreCase = true)}
                       || form.softSkills.any {it.equals(cleanSkill, ignoreCase = true)}
                       || form.customSkills.any {it.equals(cleanSkill, ignoreCase = true)}

           if (alreadyExists) {
               form
           }else {
               form.copy(customSkills = form.customSkills + cleanSkill)
           }
        }
        clearSkillsError()
    }

    fun removeCustomSkill(skill: String) {
        updateForm { form ->
            form.copy(customSkills = form.customSkills.filterNot { it == skill })
        }
        clearSkillsError()
    }

    fun validateSkills(): Boolean {
        val form = _uiState.value.formState
        val totalSelectedSkills = form.technicalSkills.size + form.softSkills.size + form.customSkills.size
        val error = if (totalSelectedSkills < 3){
            "Please select or add at least 3 skills."
        }else {
            null
        }
        _uiState.update {
            it.copy(
                skillsError = error,
                errorMessage = error
            )
        }
        return error == null
    }

    private fun clearSkillsError() {
        _uiState.update {
            it.copy(
                skillsError = null,
                errorMessage = null
            )
        }
    }

    fun validTargetRole(): Boolean{
        val targetRole = _uiState.value.formState.targetRole
        val error = if (targetRole.isBlank()){
            "Please select your target role."
        } else {
            null
        }
        _uiState.update {
            it.copy(
                targetRoleError = error,
                errorMessage = error
            )
        }
        return error == null
    }

    private fun clearTargetRoleError(){
        _uiState.update {
            it.copy(
                targetRoleError = null,
                errorMessage = null
            )
        }
    }

    fun onResumeSelected(
        uri: String,
        fileName: String
    ) {
        updateForm {
            it.copy(
                selectedResumeUri = uri,
                selectedResumeFileName = fileName
            )
        }

        _uiState.update {
            it.copy(
                resumeDetailsError = null,
                errorMessage = null,
                successMessage = "Resume selected successfully."
            )
        }
    }

    fun showResumeSelectionError(){
        _uiState.update {
            it.copy(errorMessage = "Please choose a readable resume file before analyzing.")
        }
    }

    fun clearSelectedResume() {
        updateForm {
            it.copy(
                selectedResumeUri = null,
                selectedResumeFileName = null
            )
        }
        _uiState.update {
            it.copy(
                resumeDetailsError = null,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun validateResumeDetails(): Boolean {
        val form = _uiState.value.formState
        val hasResume = form.selectedResumeUri != null || form.resumeText.isNotBlank()
        val error = if (!hasResume) {
            "Please upload your resume or paste resume text before continuing."
        } else {
            null
        }

        _uiState.update {
            it.copy(
                resumeDetailsError = error,
                errorMessage = error
            )
        }

        return error == null
    }

    private fun clearResumeDetailsError() {
        _uiState.update {
            it.copy(
                resumeDetailsError = null,
                errorMessage = null
            )
        }
    }


    fun saveProfile() {
        if(_uiState.value.isSavingProfile) return

        val isValid = validateBasicInfo() && validateSkills() && validTargetRole() && validateResumeDetails()

        if(!isValid) return

        val userId = authRepository.currentUserId
        if(userId.isNullOrBlank()){
            _uiState.update {
                it.copy(
                    errorMessage = "User session not found. Please login again.",
                    isSavingProfile = false,
                    isProfileSaved = false
                )
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSavingProfile = true,
                    isProfileSaved = false,
                    errorMessage = null,
                    successMessage = null
                )
            }

            val profile = _uiState.value.formState.toUserProfile(
                userId = userId,
                createdAt = _uiState.value.savedProfileCreatedAt ?: System.currentTimeMillis()
            )

            val result = saveProfileUseCase(profile)

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            isProfileSaved = true,
                            errorMessage = null,
                            successMessage = "Profile setup completed."
                        )
                    }
                },
                onFailure = {exception ->
                    _uiState.update {
                        it.copy(
                            isSavingProfile = false,
                            isProfileSaved = false,
                            errorMessage = exception.toProfileSetupMessage(),
                            successMessage = null
                        )
                    }
                }
            )
        }
    }


    fun resetProfileSavedState() {
        _uiState.update {
            it.copy(
                isProfileSaved = false,
                successMessage = null
            )
        }
    }

    private fun Throwable.toProfileSetupMessage(): String {
        return localizedMessage ?: "Profile setup failed. Please try again."
    }
}