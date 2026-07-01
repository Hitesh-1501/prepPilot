package com.example.preppilot.presentation.profile.setup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
    onUploadResumeClick: () -> Unit,
    onEnterManuallyClick: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()
){
    val uiState by viewModel.uiState.collectAsState()

    ProfileSetupScreen(
        uiState = uiState,
        onUploadResumeClick = {
            viewModel.selectMode(ProfileSetupMethod.UploadResume)
            onUploadResumeClick()
        },
        onEnterManuallyClick = {
            viewModel.selectMode(ProfileSetupMethod.EnterManually)
            onEnterManuallyClick()
        }
    )
}

@Composable
private fun ProfileSetupScreen(
    uiState: ProfileSetupUiState,
    onUploadResumeClick: () -> Unit,
    onEnterManuallyClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        ProfileSetupStepIndicator(
            currentStep = 1,
            totalSteps = 5
        )
        Spacer(modifier = Modifier.height(44.dp))
        ProfileSetupTitleBlock()
        Spacer(modifier = Modifier.height(30.dp))
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ){
            UploadResumeMethodCard(
                selected = uiState.selectedMethod == ProfileSetupMethod.UploadResume,
                onClick = onUploadResumeClick
            )
            EnterManuallyMethodCard(
                selected = uiState.selectedMethod == ProfileSetupMethod.EnterManually,
                onClick = onEnterManuallyClick
            )
        }
        Spacer(modifier = Modifier.height(22.dp))
        ProfileSetupInfoCard()
    }
}
