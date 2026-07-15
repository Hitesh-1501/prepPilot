package com.example.preppilot.presentation.profile.setup.manual

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.preppilot.R
import com.example.preppilot.presentation.profile.setup.ProfileSetupViewModel

@Composable
fun ManualBasicInfoRoute(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit,
    viewModel: ProfileSetupViewModel = hiltViewModel()

){

    val uiState by viewModel.uiState.collectAsState()
    val formState = uiState.formState
    val errors = uiState.basicInfoValidationErrors

    ManualBasicInfoScreen(
        fullName = formState.fullName,
        onFullNameChange = viewModel::updateFullName,
        fullNameError = errors.fullName,
        branch = formState.branch,
        onBranchChange = viewModel::updateBranch,
        branchError = errors.branch,
        graduationYear = formState.graduationYear,
        onGraduationYearChange = viewModel::updateGraduationYear,
        graduationYearError = errors.graduationYear,
        highestQualification = formState.highestQualification,
        onHighestQualificationChange = viewModel::updateHighestQualification,
        highestQualificationError = errors.highestQualification,
        onBackClick = onBackClick,
        onNextClick ={
            if (viewModel.validateBasicInfo()) {
                onNextClick()
            }
        }
    )
}


@Composable
private fun ManualBasicInfoScreen(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    fullNameError: String?,
    branch: String,
    onBranchChange: (String) -> Unit,
    branchError: String?,
    graduationYear: String,
    onGraduationYearChange: (String) -> Unit,
    graduationYearError: String?,
    highestQualification: String,
    onHighestQualificationChange: (String) -> Unit,
    highestQualificationError: String?,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
){
    var selectedAvatarRes by remember { mutableStateOf(R.drawable.profile_avtar) }
    var selectedGalleryUri by remember { mutableStateOf<Uri?>(null) }
    var showAvatarPicker by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null){
            selectedGalleryUri = uri
            showAvatarPicker = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        ManualProfileTopBar(
            currentStep = 2,
            totalSteps = 6,
            onBackClick = onBackClick
        )
        Spacer(modifier = Modifier.height(24.dp))

        ManualProfileTitleBlock(
            title = "Let's build your profile",
            subtitle = "Tell us about yourself"
        )

        Spacer(modifier = Modifier.height(24.dp))

        ManualProfileAvatar(
            selectedAvatarRes = selectedAvatarRes,
            selectedGalleryUri = selectedGalleryUri,
            onEditClick = { showAvatarPicker = true }
        )

        Spacer(modifier = Modifier.height(28.dp))

        ManualProfileTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = "Full Name",
            placeholder = "Enter Full Name",
            isError = fullNameError != null,
            supportingText = fullNameError,
            leadingIcon = Icons.Rounded.Person
        )
        ManualProfileDropDownField(
            value = branch,
            onValueChange = onBranchChange,
            label = "Branch",
            placeholder = "Choose Branch",
            leadingIcon = Icons.Rounded.AccountTree,
            options = listOf(
                "Computer Science Engineering",
                "Information Technology",
                "Electronics and Communication",
                "Mechanical Engineering",
                "Civil Engineering",
                "Electrical Engineering"
            ),
            isError = branchError != null,
            supportingText = branchError
        )

        ManualProfileDropDownField(
            value = graduationYear,
            onValueChange = onGraduationYearChange,
            label = "Graduation Year",
            placeholder = "Select Graduation Year",
            leadingIcon = Icons.Rounded.CalendarMonth,
            options = listOf(
                "2026",
                "2027",
                "2028",
                "2029",
                "2030",
                "Already Graduated"
            ),
            isError = graduationYearError != null,
            supportingText = graduationYearError
        )

        ManualProfileDropDownField(
            value = highestQualification,
            onValueChange = onHighestQualificationChange,
            label = "Highest Qualification",
            placeholder = "Select Qualification",
            leadingIcon = Icons.Rounded.School,
            options = listOf(
                "B.Tech",
                "B.E.",
                "BCA",
                "MCA",
                "M.Tech",
                "Diploma",
                "Other"
            ),
            isError = highestQualificationError != null,
            supportingText = highestQualificationError
        )
        Spacer(modifier = Modifier.height(34.dp))

        ManualProfilePrimaryButton(
            text = "Next",
            onClick = onNextClick
        )
    }

    if(showAvatarPicker){
        ManualAvtarPickerSheet(
            onDismiss = { showAvatarPicker = false },
            onAvtarSelected = { avatarRes ->
                selectedAvatarRes = avatarRes
                selectedGalleryUri = null
                showAvatarPicker = false
            },
            onChooseFromGallery = {
                galleryLauncher.launch("image/*")
            }
        )
    }
}