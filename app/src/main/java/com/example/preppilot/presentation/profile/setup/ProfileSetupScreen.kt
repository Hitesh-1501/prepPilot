package com.example.preppilot.presentation.profile.setup
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.preppilot.domain.repository.resume.ResumeExtractionRepository
import com.example.preppilot.domain.repository.resume.ResumeFilePayload
import androidx.core.net.toUri

@Composable
fun ProfileSetupRoute(
    onBackClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    onResumeAnalyzed: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val resumePickerLauncher = rememberResumePickerLauncher(
        onResumeSelected = {
            viewModel.onResumeSelected(
                uri = it.uri,
                fileName = it.fileName
            )
        }
    )

    ProfileSetupScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onChooseFileClick = {
           viewModel.resetProfileSavedState()
           resumePickerLauncher.launch(ResumeMimeTypes)
        },
        onRemoveFileClick = viewModel::clearSelectedResume,
        onEnterManuallyClick = {
            viewModel.resetProfileSavedState()
            onEnterManuallyClick()
        },
        onAnalyzeResumeClick = {
           val payload = uiState.formState.toResumeFilePayload(context = context)
            if (payload == null) {
                viewModel.showResumeSelectionError()
            } else {
                viewModel.analyzeResume(
                    resumeFilePayload = payload,
                    onAnalysisComplete = onResumeAnalyzed
                )
            }
        }
    )
}

@Composable
private fun ProfileSetupScreen(
    uiState: ProfileSetupUiState,
    onBackClick: () -> Unit,
    onChooseFileClick: () -> Unit,
    onRemoveFileClick: () -> Unit,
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
                onChooseFileClick = onChooseFileClick,
                onRemoveFileClick = onRemoveFileClick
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

private fun ProfileSetupFormState.toResumeFilePayload(context: Context): ResumeFilePayload? {
    val resumeUri = selectedResumeUri ?: return null
    val uri = resumeUri.toUri()

    return runCatching {
        val mimeType = context.contentResolver.getType(uri) ?: return null
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null

        ResumeFilePayload(
            fileName = selectedResumeFileName ?: "Selected resume",
            mimeType = mimeType,
            bytes = bytes
        )
    }.getOrNull()
}