package com.example.preppilot.presentation.profile.setup.manual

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ManualBasicInfoRoute(
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
){
    var fullName by remember { mutableStateOf("") }
    var branch by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    ManualBasicInfoScreen(
        fullName = fullName,
        onFullNameChange = { fullName = it },
        branch = branch,
        onBranchChange = { branch = it },
        year = year,
        onYearChange = { year = it },
        onBackClick = onBackClick,
        onNextClick = onNextClick
    )
}


@Composable
private fun ManualBasicInfoScreen(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    branch: String,
    onBranchChange: (String) -> Unit,
    year: String,
    onYearChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
){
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
        ManualProfileTopBar(
            currentStep = 1,
            totalSteps = 4,
            onBackClick = onBackClick
        )
        Spacer(modifier = Modifier.height(28.dp))

        ManualProfileTitleBlock(
            title = "Let's build your profile",
            subtitle = "Tell us about yourself"
        )

        Spacer(modifier = Modifier.height(26.dp))

        ManualProfileAvatar()

        Spacer(modifier = Modifier.height(30.dp))

        ManualProfileTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            label = "Full Name",
            placeholder = "Example Arjun Sharma",
            leadingIcon = Icons.Rounded.Person
        )
        ManualProfileDropDownField(
            value = branch,
            onValueChange = onBranchChange,
            label = "Branch",
            placeholder = "Computer Science Engineering",
            leadingIcon = Icons.Rounded.AccountTree,
            options = listOf(
                "Computer Science Engineering",
                "Information Technology",
                "Electronics and Communication",
                "Mechanical Engineering",
                "Civil Engineering",
                "Electrical Engineering"
            )
        )

        ManualProfileDropDownField(
            value = year,
            onValueChange = onYearChange,
            label = "Year",
            placeholder = "3rd Year",
            leadingIcon = Icons.Rounded.CalendarMonth,
            options = listOf(
                "1st Year",
                "2nd Year",
                "3rd Year",
                "4th Year",
                "Graduate"
            )
        )
        Spacer(modifier = Modifier.height(52.dp))

        ManualProfilePrimaryButton(
            text = "Next",
            onClick = onNextClick
        )
    }
}