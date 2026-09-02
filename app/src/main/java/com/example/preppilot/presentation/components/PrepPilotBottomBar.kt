package com.example.preppilot.presentation.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preppilot.domain.model.dashboard.DashboardTab

@Composable
fun PrepPilotBottomBar(
    selectedTab: DashboardTab,
    onTabClick: (DashboardTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        shadowElevation = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardTab.entries.forEach { tab ->
                PrepPilotBottomItem(
                    tab = tab,
                    isSelected = tab == selectedTab,
                    onClick = { onTabClick(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun PrepPilotBottomItem(
    tab: DashboardTab,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = when (tab) {
        DashboardTab.Home -> "Home"
        DashboardTab.Practice -> "Practice"
        DashboardTab.Reports -> "Reports"
        DashboardTab.Explore -> "Explore"
        DashboardTab.Profile -> "Profile"
    }

    val icon = when (tab) {
        DashboardTab.Home -> Icons.Rounded.Home
        DashboardTab.Practice -> Icons.Rounded.TrackChanges
        DashboardTab.Reports -> Icons.Rounded.BarChart
        DashboardTab.Explore -> Icons.Rounded.Explore
        DashboardTab.Profile -> Icons.Rounded.Person
    }

    val activeColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

    val transition = updateTransition(targetState = isSelected, label = "tabTransition")

    val scale by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 180, easing = EaseOut) },
        label = "itemScale"
    ) { state ->
        if (state) 1.0f else 0.9f
    }

    val blobAlpha by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 220) },
        label = "blobAlpha"
    ) { state ->
        if (state) 1f else 0f
    }

    val labelColor by transition.animateColor(
        transitionSpec = { tween(durationMillis = 220) },
        label = "labelColor"
    ) { state ->
        if (state) activeColor else inactiveColor
    }

    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(width = 56.dp, height = 42.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 38.dp)
                    .graphicsLayer {
                        alpha = blobAlpha
                        scaleX = if (isSelected) 1f else 0.8f
                        scaleY = if (isSelected) 1f else 0.8f
                    }
                    .shadow(
                        elevation = if (isSelected) 8.dp else 0.dp,
                        shape = RoundedCornerShape(16.dp),
                        spotColor = activeColor.copy(alpha = 0.5f)
                    )
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(secondaryColor, activeColor)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
            )
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) onPrimaryColor else inactiveColor,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp
            ),
            color = labelColor
        )
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(4.dp)
                .graphicsLayer {
                    alpha = blobAlpha
                    scaleX = blobAlpha
                }
                .background(activeColor, CircleShape)
        )
    }
}
