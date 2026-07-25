package com.example.preppilot.domain.repository.resume

import com.example.preppilot.domain.model.resume.ResumeExtraction

data class ResumeFilePayload(
    val fileName: String,
    val mimeType: String,
    val bytes: ByteArray
) {

    init {
        require(fileName.isNotBlank()) { "Resume file name is required." }
        require(mimeType.isNotBlank()) { "Resume file type is required." }
        require(bytes.isNotEmpty()) { "Resume file is empty." }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ResumeFilePayload

        if (fileName != other.fileName) return false
        if (mimeType != other.mimeType) return false
        if (!bytes.contentEquals(other.bytes)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + mimeType.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }

}
interface ResumeExtractionRepository {
    suspend fun extractResume(resumeText: String): Result<ResumeExtraction>
    suspend fun extractResume(filePayload: ResumeFilePayload): Result<ResumeExtraction>
}