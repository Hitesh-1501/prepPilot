package com.example.preppilot.presentation.onboarding

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.preppilot.R
import kotlinx.coroutines.launch

internal const val ONBOARDING_PAGE_COUNT = 3

@Composable
fun OnboardingRoute(
    onCreateAccount: () -> Unit,
    onLoginClick: () -> Unit
) {
    OnboardingScreen(
        onCreateAccount = onCreateAccount,
        onLoginClick = onLoginClick
    )
}


@Composable
private fun OnboardingScreen(
    onCreateAccount: () -> Unit,
    onLoginClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = {ONBOARDING_PAGE_COUNT})
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier.fillMaxSize()

        ) {page ->
            OnboardingPage(
                page = page,
                pagerCurrentPageOffset = pagerState.currentPageOffsetFraction,
                pagerCurrentPage = pagerState.currentPage,
                onSkip = onLoginClick,
                onLoginClick = onLoginClick,
                onBack = {
                    scope.launch { pagerState.animateScrollToPage(page - 1) }
                },
                onNext = {
                    if (page == ONBOARDING_PAGE_COUNT - 1){
                        onCreateAccount()
                    } else{
                        scope.launch { pagerState.animateScrollToPage(page + 1) }
                    }
                }
            )
        }
    }
}

@Composable
private fun OnboardingPage(
    page: Int,
    pagerCurrentPageOffset: Float,
    pagerCurrentPage: Int,
    onSkip: () -> Unit,
    onLoginClick: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val pageData = onboardingPages[page]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 4.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        OnboardingTopBar(
            currentPage = page,
            pagerCurrentPage = pagerCurrentPage,
            pagerCurrentPageOffset = pagerCurrentPageOffset,
            onSkip = onSkip
        )

        if (page == 0){
            Spacer(Modifier.height(8.dp))
            OnboardingBrandHeader()
        }else{
            Spacer(Modifier.height(16.dp))
        }
        OnboardingHighlightedTitle(
            text = pageData.title,
            highlightedText = pageData.highlightedText,
            modifier = Modifier.padding(top = if (page == 0) 12.dp else 0.dp)
        )

        OnboardingDescription(
            text = pageData.description,
            modifier = Modifier.padding(top = 10.dp)
        )

        OnboardingArtwork(
            image = pageData.image,
            description = pageData.imageDescription,
            height = 320.dp ,
            useAspectRatio = page != 0,
            aspectRatio = if (page == 2) 0.60f else 0.95f,
            showGradientBackground = page == 2,
            modifier = Modifier.padding(top = 12.dp)
        )

        if (page == 0) {
            OnboardingPageIndicator(
                currentPage = page,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        if (page == 1){
            Spacer(Modifier.height(8.dp))
            OnboardingFeatureCard(
                icon = {
                    Icon(
                        Icons.Rounded.Mic,
                        contentDescription = null,
                    )
                },
                title = "Realistic Interviews",
                description = "Experience role-specific questions just like real interviews."
            )

            OnboardingFeatureCard(
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                title = "AI Feedback",
                description = "Get instant, actionable feedback on your answers.",
                accent = MaterialTheme.colorScheme.tertiary
            )
            OnboardingFeatureCard(
                icon = { Icon(Icons.Rounded.TrendingUp, contentDescription = null) },
                title = "Track Improvement",
                description = "Monitor progress and identify areas to improve."
            )
        }

        Spacer(Modifier.height(if (page == 1) 12.dp else 20.dp))


        if (page == 0){
            OnboardingPrimaryButton(
                text = "Get Started",
                onClick = onNext,
                trailingIcon = {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            )
            Spacer(Modifier.height(12.dp))
            OnboardingLoginButton(onClick = onLoginClick)

        }else{
            OnboardingBottomControls(
                page = page,
                onBack = onBack,
                onNext = onNext
            )
        }
    }
}

internal data class OnboardingPageData(
    val title: String,
    val highlightedText: String,
    val description: String,
    @DrawableRes val image: Int,
    val imageDescription: String
)

private val onboardingPages = listOf(
    OnboardingPageData(
        title = "Your AI Co-Pilot for Interview Success",
        highlightedText = "Interview Success",
        description = "Practice smarter, get personalized feedback, and ace every interview with confidence.",
        image = R.drawable.onboarding_transparent_one,
        imageDescription = "Student preparing for interviews with PrepPilot"
    ),
    OnboardingPageData(
        title = "Practice Real. Improve Every Time.",
        highlightedText = "Improve",
        description = "AI-powered mock interviews with real-time evaluation and smart feedback to help you grow.",
        image = R.drawable.onboarding_transparent_two,
        imageDescription = "AI mock interview in progress"
    ),
    OnboardingPageData(
        title = "All Your Progress, All in One Place.",
        highlightedText = "One Place.",
        description = "Detailed insights, performance trends, and personalized recommendations to keep you ahead.",
        image = R.drawable.onboarding_transparent_three,
        imageDescription = "PrepPilot progress dashboard preview"
    )
)
