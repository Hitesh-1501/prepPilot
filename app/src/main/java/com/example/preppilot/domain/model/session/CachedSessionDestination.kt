package com.example.preppilot.domain.model.session

enum class CachedSessionDestination(val value: String) {
    Unauthenticated("unauthenticated"),
    ProfileSetup("profile_setup"),
    Dashboard("dashboard");

    companion object {
        fun fromValue(value: String?): CachedSessionDestination? {
            return entries.firstOrNull { it.value == value }
        }
    }
}