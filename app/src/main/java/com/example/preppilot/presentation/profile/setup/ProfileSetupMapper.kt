package com.example.preppilot.presentation.profile.setup

import com.example.preppilot.domain.model.ProfileExperience
import com.example.preppilot.domain.model.ProfileProject
import com.example.preppilot.domain.model.ResumeInfo
import com.example.preppilot.domain.model.UserProfile

fun ProfileSetupFormState.toUserProfile(
    userId: String,
    createdAt: Long = System.currentTimeMillis(),
    updatedAt: Long = System.currentTimeMillis()
): UserProfile {
    return UserProfile(
        userId = userId,
        fullName = fullName.trim(),
        branch = branch,
        graduationYear = graduationYear,
        highestQualification = highestQualification,
        technicalSkills = technicalSkills,
        softSkills = softSkills,
        customSkills = customSkills,
        targetRole = targetRole,
        preferredDomain = preferredDomain.trim(),
        preferredCompanies = preferredCompanies,
        resume = ResumeInfo(
            fileName = selectedResumeFileName,
            uri = selectedResumeUri,
            text = resumeText.trim()
        ),
        projects = projectExperiences
            .filter { it.type == ProjectExperienceType.Project }
            .map {
               it.toProfileProject()
            },
        experiences = projectExperiences
            .filter { it.type == ProjectExperienceType.Experience }
            .map {
               it.toProfileExperience()
            },
        isProfileCompleted = true,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

private fun ProjectExperienceForm.toProfileProject(): ProfileProject {
    return ProfileProject(
        id = id,
        title = title,
        organization = organization,
        techStack = roleOrTechStack,
        startDate = startDate,
        endDate = endDate,
        description = description,
        achievements = achievements
    )
}

private fun ProjectExperienceForm.toProfileExperience(): ProfileExperience {
    return ProfileExperience(
        id = id,
        jobTitle = title,
        companyName = organization,
        responsibilities = roleOrTechStack,
        startDate = startDate,
        endDate = endDate,
        description = description,
        achievements = achievements
    )
}