package com.example.preppilot.data.gemini

import com.example.preppilot.domain.model.resume.ResumeExtraction
import com.example.preppilot.domain.model.user.ProfileExperience
import com.example.preppilot.domain.model.user.ProfileProject
import com.example.preppilot.domain.repository.resume.ResumeExtractionRepository
import com.example.preppilot.domain.repository.resume.ResumeFilePayload
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.content
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject

class GeminiResumeExtractionRepository @Inject constructor(
    private val generativeModel: GenerativeModel
): ResumeExtractionRepository {
    override suspend fun extractResume(resumeText: String): Result<ResumeExtraction> = runCatching {
        val response = generativeModel.generateContent(
            GeminiResumeExtractionPrompt.build(resumeText)
        )
        val responseText = response.text.orEmpty()
        parseExtraction(responseText)
    }

    override suspend fun extractResume(filePayload: ResumeFilePayload): Result<ResumeExtraction> = runCatching {
        val response = generativeModel.generateContent(
            content {
                inlineData(filePayload.bytes, filePayload.mimeType)
                text(GeminiResumeExtractionPrompt.buildForFile(filePayload.fileName))
            }
        )
        val responseText = response.text.orEmpty()
        parseExtraction(responseText)
    }

    private fun parseExtraction(responseText: String): ResumeExtraction{
        val json = JSONObject(responseText.extractJsonObject())

        return ResumeExtraction(
            fullName = json.optString("fullName"),
            branch = json.optString("branch"),
            graduationYear = json.optString("graduationYear"),
            highestQualification = json.optString("highestQualification"),
            technicalSkills = json.optStringArray("technicalSkills"),
            softSkills = json.optStringArray("softSkills"),
            targetRole = json.optString("targetRole"),
            preferredDomain = json.optString("preferredDomain"),
            preferredCompanies = json.optStringArray("preferredCompanies"),
            projects = json.optJSONArray("projects").toProjects(),
            experiences = json.optJSONArray("experiences").toExperiences(),
            rawSummary = json.optString("rawSummary")

        )
    }


    private fun String.extractJsonObject(): String {
        val withoutCodeFence =  replace("```json", "").replace("```", "").trim()
        val startIndex = withoutCodeFence.indexOf('{')
        val endIndex = withoutCodeFence.lastIndexOf('}')
        require(startIndex >= 0 && endIndex > startIndex) {
            "Gemini response did not contain a JSON object."
        }
        return withoutCodeFence.substring(startIndex,endIndex + 1)
    }

    private fun JSONObject.optStringArray(key: String): List<String> =
        optJSONArray(key).toStringList()

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { index -> optString(index).trim() }
            .filter { it.isNotBlank() }
    }

    private fun JSONArray?.toProjects(): List<ProfileProject> {
        if (this == null) return emptyList()
        return List(length()) { index -> optJSONObject(index) }
            .mapNotNull { project ->
                project?.let {
                    ProfileProject(
                        title = it.optString("title"),
                        organization = it.optString("organization"),
                        techStack = it.optString("techStack"),
                        startDate = it.optString("startDate"),
                        endDate = it.optString("endDate"),
                        description = it.optString("description"),
                        achievements = it.optString("achievements")
                    )
                }
            }
    }


    private fun JSONArray?.toExperiences(): List<ProfileExperience> {
        if (this == null) return emptyList()
        return List(length()) { index -> optJSONObject(index) }
            .mapNotNull { experience ->
                experience?.let {
                    ProfileExperience(
                        jobTitle = it.optString("jobTitle"),
                        companyName = it.optString("companyName"),
                        responsibilities = it.optString("responsibilities"),
                        startDate = it.optString("startDate"),
                        endDate = it.optString("endDate"),
                        description = it.optString("description"),
                        achievements = it.optString("achievements")
                    )
                }
            }
    }
}