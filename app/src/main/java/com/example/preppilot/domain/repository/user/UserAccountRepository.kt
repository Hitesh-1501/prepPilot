package com.example.preppilot.domain.repository.user

interface UserAccountRepository {
    suspend fun syncCurrentUser(fullName: String? = null): Result<Unit>
}