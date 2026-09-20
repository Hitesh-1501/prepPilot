package com.example.preppilot.presentation.interview

import androidx.compose.runtime.Composable
import com.example.preppilot.presentation.dashboard.DashboardPlaceholderRoute

@Composable
fun InterviewRoute(
    onBackClick: () -> Unit
) {
    InterviewTypeSelectionRoute(
        onBackClick = onBackClick,
        onContinueClick = {

        }
    )
}