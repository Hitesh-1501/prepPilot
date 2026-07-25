package com.example.preppilot.data.gemini

object GeminiResumeExtractionPrompt {
    fun build(resumeText: String): String = """
        
        ${baseInstructions()}

        Resume text:
        ${resumeText.take(MAX_RESUME_TEXT_LENGTH)}
        """.trimIndent()

    fun buildForFile(fileName: String): String = """
        ${baseInstructions()}

        Resume file name: $fileName
        Read the attached resume file and extract the candidate profile information from it.
        """.trimIndent()


    private fun baseInstructions(): String = """

        You are PrepPilot's resume parser. Extract candidate profile information from the resume text.

        Return only valid JSON. Do not include markdown, comments, explanations, or code fences.
        If a field is not present, use an empty string or empty array.
        Keep inferred values conservative and based only on the resume content.

        JSON schema:
        {
          "fullName": "",
          "branch": "",
          "graduationYear": "",
          "highestQualification": "",
          "technicalSkills": [],
          "softSkills": [],
          "targetRole": "",
          "preferredDomain": "",
          "preferredCompanies": [],
          "projects": [
            {
              "title": "",
              "organization": "",
              "techStack": "",
              "startDate": "",
              "endDate": "",
              "description": "",
              "achievements": ""
            }
          ],
          "experiences": [
            {
              "jobTitle": "",
              "companyName": "",
              "responsibilities": "",
              "startDate": "",
              "endDate": "",
              "description": "",
              "achievements": ""
            }
          ],
          "rawSummary": ""
        }
        """.trimIndent()

    private const val MAX_RESUME_TEXT_LENGTH = 30_000
}