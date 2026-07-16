package com.example.preppilot.presentation.profile.setup

data class ProfileSetupFormState(
    val fullName: String = "",
    val branch: String = "",
    val graduationYear: String = "",
    val highestQualification: String = "",
    val technicalSkills: List<String> = emptyList(),
    val softSkills: List<String> = emptyList(),
    val customSkills: List<String> = emptyList(),
    val targetRole: String = "",
    val preferredDomain: String = "",
    val preferredCompanies: List<String> = emptyList(),
    val selectedResumeFileName: String? = null,
    val selectedResumeUri: String? = null,
    val resumeText: String = "",
    val projectExperiences: List<ProjectExperienceForm> = emptyList()
)
data class ProjectExperienceForm(
    val id: String,
    val type: ProjectExperienceType = ProjectExperienceType.Project,
    val title: String = "",
    val organization: String = "",
    val roleOrTechStack: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val description: String = "",
    val achievements: String = ""
)

enum class ProjectExperienceType {
    Project,
    Experience
}
