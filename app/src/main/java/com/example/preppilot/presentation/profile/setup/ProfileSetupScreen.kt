package com.example.preppilot.presentation.profile.setup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun ProfileSetupRoute(
    onBackClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onResumeAnalyzed: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsState()


    ProfileSetupScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onChooseFileClick = viewModel::onChooseFileClick,
        onEnterManuallyClick = onEnterManuallyClick,
        onAnalyzeResumeClick = {
            viewModel.analyzeResume(onAnalysisComplete = onResumeAnalyzed)
        }
    )
}

@Composable
private fun ProfileSetupScreen(
    uiState: ProfileSetupUiState,
    onBackClick: () -> Unit,
    onChooseFileClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onAnalyzeResumeClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProfileSetupTopBar(
                currentStep = 1,
                totalSteps = 6,
                onBackClick = onBackClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            ProfileSetupTitleBlock(
                title = "Upload your resume",
                subtitle = "Upload your resume and let our AI analyze it to personalize your interview experience."
            )
            Spacer(modifier = Modifier.height(22.dp))

            ProfileResumeUploadCard(
                selectedFileName = uiState.formState.selectedResumeFileName,
                onChooseFileClick = onChooseFileClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            ProfileManualEntrySection(
                onEnterManuallyClick = onEnterManuallyClick
            )
            Spacer(modifier = Modifier.height(22.dp))

            ProfileSetupErrorMessage(
                message = uiState.errorMessage
            )
            ProfileSetupSuccessMessage(
                message = uiState.successMessage
            )

            ProfileAnalyzeResumeButton(
                isLoading = uiState.isAnalyzingResume,
                onClick = onAnalyzeResumeClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            ProfileSecureDataText()
        }
        if (uiState.isAnalyzingResume) {
            ProfileAnalyzeLoadingOverlay(
                progress = uiState.analysisProgress,
                message = uiState.analysisMessage ?: "Analyzing your resume..."
            )
        }
    }
}
