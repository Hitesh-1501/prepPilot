package com.example.preppilot.presentation.interview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class InterviewSummaryViewModel @Inject constructor() : ViewModel() {

    // Temporary data. Real Gemini evaluation will replace this later.
    val uiState = InterviewSummaryUiState()
}