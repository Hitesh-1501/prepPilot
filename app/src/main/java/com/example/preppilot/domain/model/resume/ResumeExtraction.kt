package com.example.preppilot.domain.model.resume

import com.example.preppilot.domain.model.user.ProfileExperience
import com.example.preppilot.domain.model.user.ProfileProject

data class ResumeExtraction(
    val fullName: String = "",
    val branch: String = "",
    val graduationYear: String = "",
    val highestQualification: String = "",
    val technicalSkills: List<String> = emptyList(),
    val softSkills: List<String> = emptyList(),
    val targetRole: String = "",
    val preferredDomain: String = "",
    val preferredCompanies: List<String> = emptyList(),
    val projects: List<ProfileProject> = emptyList(),
    val experiences: List<ProfileExperience> = emptyList(),
    val rawSummary: String = ""
)
