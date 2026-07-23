package com.example.preppilot.domain.model.user

data class UserProfile(
    val userId: String = "",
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
    val resume: ResumeInfo = ResumeInfo(),
    val projects: List<ProfileProject> = emptyList(),
    val experiences: List<ProfileExperience> = emptyList(),
    val isProfileCompleted: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L

)

data class ResumeInfo(
    val fileName: String? = null,
    val uri: String? = null,
    val text: String = ""
)
data class ProfileProject(
    val id: String = "",
    val title: String = "",
    val organization: String = "",
    val techStack: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val description: String = "",
    val achievements: String = ""
)

data class ProfileExperience(
    val id: String = "",
    val jobTitle: String = "",
    val companyName: String = "",
    val responsibilities: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val description: String = "",
    val achievements: String = ""
)