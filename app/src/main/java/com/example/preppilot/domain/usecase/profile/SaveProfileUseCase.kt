package com.example.preppilot.domain.usecase.profile

import com.example.preppilot.domain.model.user.UserProfile
import com.example.preppilot.domain.repository.profilesetup.ProfileRepository
import javax.inject.Inject

class SaveProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(profile: UserProfile): Result<Unit>{
        val validationError = validateProfile(profile)
        if(validationError != null) {
            return Result.failure(IllegalArgumentException(validationError))
        }
        val currentTime = System.currentTimeMillis()
        val profileToSave = profile.copy(
            fullName = profile.fullName.trim(),
            branch = profile.branch.trim(),
            graduationYear = profile.graduationYear.trim(),
            highestQualification = profile.highestQualification.trim(),
            targetRole = profile.targetRole.trim(),
            preferredDomain = profile.preferredDomain.trim(),
            resume = profile.resume.copy(text = profile.resume.text.trim()),
            isProfileCompleted = true,
            createdAt = profile.createdAt.takeIf { it > 0L } ?: currentTime,
            updatedAt = currentTime
        )
        return profileRepository.saveProfile(profileToSave)
    }

    private fun validateProfile(profile: UserProfile): String? {
        return when {
            profile.userId.isBlank() -> "User session not found. Please login again."
            profile.fullName.isBlank() -> "Full name is required."
            profile.branch.isBlank() -> "Branch is required."
            profile.graduationYear.isBlank() -> "Graduation year is required."
            profile.highestQualification.isBlank() -> "Highest qualification is required."
            profile.allSkills.size < MIN_SKILL_COUNT -> "Please add at least three skills."
            profile.targetRole.isBlank() -> "Target role is required."
            profile.resume.fileName.isNullOrBlank() &&
                    profile.resume.uri.isNullOrBlank() &&
                    profile.resume.text.isBlank() -> "Resume is required."
            else -> null
        }
    }


    private val UserProfile.allSkills: List<String>
        get() = technicalSkills + softSkills + customSkills

    private companion object {
        const val MIN_SKILL_COUNT = 3
    }
}