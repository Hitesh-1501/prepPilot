package com.example.preppilot.presentation.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

internal const val ONBOARDING_PAGE_COUNT = 3
@Composable
internal fun OnboardingPrimaryButton(
    text: String,
    onClick: () -> Unit,
    trailingIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ){
            Spacer(Modifier.size(24.dp))
            Text(
                text = text,
                modifier = modifier.weight(1f),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center){
                CompositionLocalProvider(
                    LocalContentColor provides Color.White,
                    content = trailingIcon
                )
            }
        }
    }
}

@Composable
internal fun OnboardingBottomControls(
    page: Int,
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ){

        OutlinedButton(
            onClick = onBack,
            modifier = modifier.size(58.dp),
            shape = RoundedCornerShape(14.dp),
            contentPadding = ButtonDefaults.ContentPadding
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous page")
        }
        OnboardingPrimaryButton(
            text = if(page == ONBOARDING_PAGE_COUNT - 1) "Let's Go!" else "Next",
            onClick = onNext,
            modifier = modifier.weight(1f),
            trailingIcon = {
                Icon(
                    imageVector = if (page == ONBOARDING_PAGE_COUNT - 1){
                        Icons.Rounded.RocketLaunch
                    }else{
                        Icons.AutoMirrored.Rounded.ArrowForward
                    },
                    contentDescription = null
                )
            }
        )
    }
}