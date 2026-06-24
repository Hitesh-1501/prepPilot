package com.example.preppilot.presentation.onboarding


import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preppilot.R


private val ButtonHeight = 56.dp
private val ButtonCornerRadius = 16.dp
private val ButtonIconSize = 24.dp


private val CardCornerRadius = 14.dp
private val CardIconBoxSize = 48.dp
private val CardIconBoxCorner = 12.dp

private val ProgressDotRadius = 6.dp
private val ProgressLineLen = 44.dp

@Composable
internal fun OnboardingTopBar(
    currentPage: Int,
    pagerCurrentPage: Int,
    pagerCurrentPageOffset: Float,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
){
    Box(
        modifier = modifier.fillMaxWidth()
            .padding(top = 8.dp)
            .height(44.dp)
    ) {
        if (currentPage > 0) {
            OnboardingStepProgressBar(
                totalSteps = ONBOARDING_PAGE_COUNT,
                currentStep = pagerCurrentPage,
                pageOffset = pagerCurrentPageOffset,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        TextButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.CenterEnd),
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            ),
        ) {
            Text(
                text = "Skip",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
internal fun OnboardingStepProgressBar(
    totalSteps: Int,
    currentStep: Int,
    pageOffset: Float,
    modifier: Modifier = Modifier
) {
    val primary  = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)


    val animatedStep by animateFloatAsState(
        targetValue = currentStep.toFloat(),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "settledStepAnim"
    )

    val dotPx    = ProgressDotRadius
    val lineLen  = ProgressLineLen
    val totalWidth = (dotPx * 2 * totalSteps) + (lineLen * (totalSteps - 1))

    Box(
        modifier = modifier
            .width(totalWidth)
            .height(dotPx * 2)
            .drawBehind {
                val dp = dotPx.toPx()
                val lp = lineLen.toPx()
                val cy = size.height / 2f
                val sw = 3.5.dp.toPx()   // slightly thicker stroke

                for (i in 0 until totalSteps) {
                    val cx = dp + i * (dp * 2f + lp)

                    if (i < totalSteps - 1) {
                        val lx0 = cx + dp
                        val lx1 = cx + dp + lp

                        drawLine(
                            color = inactive,
                            start = Offset(lx0, cy),
                            end = Offset(lx1, cy),
                            strokeWidth = sw,
                            cap = StrokeCap.Round
                        )


                        val baseFill  = (animatedStep - i).coerceIn(0f, 1f)
                        val swipeFill = if (i == currentStep) pageOffset.coerceIn(0f, 1f) else 0f
                        val fill      = maxOf(baseFill, swipeFill)

                        if (fill > 0f) {
                            drawLine(
                                color = primary,
                                start = Offset(lx0, cy),
                                end = Offset(lx0 + lp * fill, cy),
                                strokeWidth = sw,
                                cap = StrokeCap.Round
                            )
                        }
                    }


                    val dotFill = (animatedStep - i + 1f).coerceIn(0f, 1f)
                    val dotColor = if (dotFill >= 1f) primary else inactive
                    drawCircle(
                        color  = dotColor,
                        radius = dp,
                        center = Offset(cx, cy)
                    )
                }
            }
    )
}

@Composable
internal fun OnboardingBrandHeader(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.preppilot_logo),
            contentDescription = "PrepPilot logo",
            modifier = Modifier.size(200.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
internal fun OnboardingHighlightedTitle(
    text: String,
    highlightedText: String,
    modifier: Modifier = Modifier
) {
    val start = text.indexOf(highlightedText)

    Text(
        text = buildAnnotatedString {
            if (start < 0){
                append(text)
            } else {
                append(text.substring(0,start))
                withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)){
                    append(highlightedText)
                }
                append(text.substring(start + highlightedText.length))
            }
        },
        modifier = modifier,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        lineHeight = 36.sp
    )
}


@Composable
internal fun OnboardingDescription(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        lineHeight = 24.sp
    )
}

@Composable
internal fun OnboardingArtwork(
    @DrawableRes image: Int,
    description: String,
    height: Dp,
    modifier: Modifier = Modifier,
    showGradientBackground: Boolean = false,
    useAspectRatio: Boolean = false,
    aspectRatio: Float = 1f
) {

    val imageModifier = if(useAspectRatio) {
        Modifier.fillMaxWidth().aspectRatio(aspectRatio)
    }else{
        Modifier.fillMaxWidth().height(height)
    }


    if(showGradientBackground) {
        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary

        Box(
            modifier = modifier
                .fillMaxWidth()
                .then(imageModifier)
                .clip(RoundedCornerShape(20.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.18f),
                            secondary.copy(alpha = 0.28f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ){
            Image(
                painter = painterResource(image),
                contentDescription = description,
                modifier = modifier.fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                contentScale = ContentScale.Fit
            )
        }
    }else{
        Image(
            painter = painterResource(image),
            contentDescription = description,
            modifier = modifier
                .then(imageModifier),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
internal fun OnboardingFeatureCard(
    icon: @Composable () -> Unit,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(CardCornerRadius),
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ){
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ){
            Box(
                modifier = Modifier
                    .size(CardIconBoxSize)
                    .clip(RoundedCornerShape(CardIconBoxCorner))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides Color.White,
                    content = icon
                )
            }
            Column(modifier = Modifier.padding(start = 14.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 18.sp
                )
            }
        }
    }
}


@Composable
internal fun OnboardingPageIndicator(
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ){
        repeat(ONBOARDING_PAGE_COUNT) {index ->
            val isActive = index == currentPage
            Box(
                modifier = Modifier
                    .then(
                        if (isActive)
                            Modifier
                            .width(22.dp)
                            .height(9.dp)
                        else Modifier.size(9.dp)
                    )
                    .clip(CircleShape)
                    .background(
                        if (isActive) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )
            )
        }
    }
}

@Composable
internal fun OnboardingPrimaryButton(
    text: String,
    onClick: () -> Unit,
    trailingIcon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(ButtonHeight),
        shape = RoundedCornerShape(ButtonCornerRadius),
        color = Color.Transparent
    ){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    ),
                    shape = RoundedCornerShape(ButtonCornerRadius)
                ),
            contentAlignment = Alignment.Center
        ){
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Spacer(Modifier.size(ButtonIconSize))

                Text(
                    text = text,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier.size(ButtonIconSize),
                    contentAlignment = Alignment.Center
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides Color.White,
                        content = trailingIcon
                    )
                }
            }
        }
    }
}

@Composable
internal fun OnboardingLoginButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight),
        shape = RoundedCornerShape(ButtonCornerRadius),
        border = BorderStroke(
            width = 1.5.dp,
            color = MaterialTheme.colorScheme.primary
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Person,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "I already have an account",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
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
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ){

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .size(width = 72.dp, height = ButtonHeight),
            shape = RoundedCornerShape(ButtonCornerRadius),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Previous page",
                modifier = Modifier.size(24.dp)
            )
        }
        OnboardingPrimaryButton(
            text = if(page == ONBOARDING_PAGE_COUNT - 1) "Let's Go!" else "Next",
            onClick = onNext,
            modifier = Modifier.weight(1f),
            trailingIcon = {
                Icon(
                    imageVector = if (page == ONBOARDING_PAGE_COUNT - 1){
                        Icons.Rounded.RocketLaunch
                    }else{
                        Icons.AutoMirrored.Rounded.ArrowForward
                    },
                    contentDescription = null,
                    modifier = Modifier.size(ButtonIconSize)
                )
            }
        )
    }
}