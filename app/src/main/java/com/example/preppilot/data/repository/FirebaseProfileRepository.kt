package com.example.preppilot.data.repository

import com.example.preppilot.domain.model.user.ProfileExperience
import com.example.preppilot.domain.model.user.ProfileProject
import com.example.preppilot.domain.model.user.ResumeInfo
import com.example.preppilot.domain.model.user.UserProfile
import com.example.preppilot.domain.repository.profilesetup.ProfileRepository
import com.example.preppilot.domain.repository.user.UserAccountRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseProfileRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val userAccountRepository: UserAccountRepository
): ProfileRepository {


    override suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        return try {
            userAccountRepository.syncCurrentUser(profile.fullName).getOrElse {
                throw it
            }

            currentProfileDocument(profile.userId)
                .set(profile.toFirestoreMap())
                .await()

            Result.success(Unit)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun getProfile(userId: String): Result<UserProfile?> {
        return try {
            val profileDocument = currentProfileDocument(userId).get().await()
            if(profileDocument.exists()) {
                return Result.success(profileDocument.toUserProfileOrNull())
            }
            val legacyDocument = firestore
                .collection(LEGACY_PROFILES_COLLECTION)
                .document(userId)
                .get()
                .await()
            val legacyProfile = legacyDocument.toUserProfileOrNull()
                ?: return Result.success(null)
            currentProfileDocument(userId)
                .set(legacyProfile.toFirestoreMap())
                .await()
            Result.success(legacyProfile)
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    override suspend fun isProfileCompleted(userId: String): Result<Boolean> {
        return getProfile(userId).map { profile ->
            profile?.isProfileCompleted == true
        }
    }

    private fun currentProfileDocument(userId: String) =
        firestore
            .collection(USERS_COLLECTION)
            .document(userId)
            .collection(PROFILE_SUBCOLLECTION)
            .document(CURRENT_PROFILE_DOCUMENT)
    private fun DocumentSnapshot.getStringList(field: String): List<String> {
        return (get(field) as? List<*>)?.mapNotNull { it as? String }.orEmpty()
    }

    private fun UserProfile.toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "fullName" to fullName,
            "branch" to branch,
            "graduationYear" to graduationYear,
            "highestQualification" to highestQualification,
            "technicalSkills" to technicalSkills,
            "softSkills" to softSkills,
            "customSkills" to customSkills,
            "targetRole" to targetRole,
            "preferredDomain" to preferredDomain,
            "preferredCompanies" to preferredCompanies,
            "resume" to resume.toFirestoreMap(),
            "projects" to projects.map { it.toFirestoreMap() },
            "experiences" to experiences.map { it.toFirestoreMap() },
            IS_PROFILE_COMPLETED_FIELD to isProfileCompleted,
            "createdAt" to createdAt,
            "updatedAt" to updatedAt
        )
    }



    private fun ResumeInfo.toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "fileName" to fileName,
            "uri" to uri,
            "text" to text
        )
    }

    private fun ProfileProject.toFirestoreMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "title" to title,
            "organization" to organization,
            "techStack" to techStack,
            "startDate" to startDate,
            "endDate" to endDate,
            "description" to description,
            "achievements" to achievements
        )
    }

    private fun ProfileExperience.toFirestoreMap(): Map<String, Any?>{
        return mapOf(
            "id" to id,
            "jobTitle" to jobTitle,
            "companyName" to companyName,
            "responsibilities" to responsibilities,
            "startDate" to startDate,
            "endDate" to endDate,
            "description" to description,
            "achievements" to achievements
        )
    }

    private fun DocumentSnapshot.toUserProfileOrNull(): UserProfile? {
        if (!exists()) return null

        return try {
            UserProfile(
                userId = getString("userId") ?: id,
                fullName = getString("fullName").orEmpty(),
                branch = getString("branch").orEmpty(),
                graduationYear = getString("graduationYear").orEmpty(),
                highestQualification = getString("highestQualification").orEmpty(),
                technicalSkills = getStringList("technicalSkills"),
                softSkills = getStringList("softSkills"),
                customSkills = getStringList("customSkills"),
                targetRole = getString("targetRole").orEmpty(),
                preferredDomain = getString("preferredDomain").orEmpty(),
                preferredCompanies = getStringList("preferredCompanies"),
                resume = getResumeInfo(),
                projects = getProjects(),
                experiences = getExperiences(),
                isProfileCompleted = getBoolean(IS_PROFILE_COMPLETED_FIELD) ?: false,
                createdAt = getLong("createdAt") ?: 0L,
                updatedAt = getLong("updatedAt") ?: 0L
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun DocumentSnapshot.getResumeInfo(): ResumeInfo {
        val resumeMap = get("resume") as? Map<*,*> ?: return ResumeInfo()

        return ResumeInfo(
            fileName = resumeMap["fileName"] as? String,
            uri = resumeMap["uri"] as? String,
            text = resumeMap["text"] as? String ?: ""
        )

    }


    private fun DocumentSnapshot.getProjects(): List<ProfileProject> {
        return (get("projects") as? List<*>)
            ?.mapNotNull { it as? Map<*, *> }
            ?.map { map ->
                ProfileProject(
                    id = map["id"] as? String ?: "",
                    title = map["title"] as? String ?: "",
                    organization = map["organization"] as? String ?: "",
                    techStack = map["techStack"] as? String ?: "",
                    startDate = map["startDate"] as? String ?: "",
                    endDate = map["endDate"] as? String ?: "",
                    description = map["description"] as? String ?: "",
                    achievements = map["achievements"] as? String ?: ""
                )
            }
            .orEmpty()
    }


    private fun DocumentSnapshot.getExperiences(): List<ProfileExperience> {
        return (get("experiences") as? List<*>)
            ?.mapNotNull { it as? Map<*,*> }
            ?.map { map ->
                ProfileExperience(
                    id = map["id"] as? String ?: "",
                    jobTitle = map["jobTitle"] as? String ?: "",
                    companyName = map["companyName"] as? String ?: "",
                    responsibilities = map["responsibilities"] as? String ?: "",
                    startDate = map["startDate"] as? String ?: "",
                    endDate = map["endDate"] as? String ?: "",
                    description = map["description"] as? String ?: "",
                    achievements = map["achievements"] as? String ?: ""
                )
            }
            .orEmpty()
    }

    private companion object {
        const val USERS_COLLECTION = "users"
        const val PROFILE_SUBCOLLECTION = "profile"
        const val CURRENT_PROFILE_DOCUMENT = "current"
        const val LEGACY_PROFILES_COLLECTION = "profiles"
        const val IS_PROFILE_COMPLETED_FIELD = "profileCompleted"
    }

}

