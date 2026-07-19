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
                ProfileProject(
                    id = it.id,
                    title = it.title.trim(),
                    organization = it.organization.trim(),
                    techStack = it.roleOrTechStack.trim(),
                    startDate = it.startDate,
                    endDate = it.endDate,
                    description = it.description.trim(),
                    achievements = it.achievements.trim()
                )
            },
        experiences = projectExperiences
            .filter { it.type == ProjectExperienceType.Experience }
            .map {
                ProfileExperience(
                    id = it.id,
                    jobTitle = it.title.trim(),
                    companyName = it.organization.trim(),
                    responsibilities = it.roleOrTechStack.trim(),
                    startDate = it.startDate,
                    endDate = it.endDate,
                    description = it.description.trim(),
                    achievements = it.achievements.trim()
                )
            },
        isProfileCompleted = true,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}