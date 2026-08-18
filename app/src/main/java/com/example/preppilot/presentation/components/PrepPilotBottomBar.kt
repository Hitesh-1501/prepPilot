package com.example.preppilot.presentation.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preppilot.presentation.dashboard.DashboardTab

@Composable
fun PrepPilotBottomBar(
    selectedTab: DashboardTab,
    onTabClick: (DashboardTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardTab.entries.forEach { tab ->
                PrepPilotBottomItem(
                    tab = tab,
                    isSelected = tab == selectedTab,
                    onClick = { onTabClick(tab) }
                )
            }
        }
    }
}

@Composable
private fun PrepPilotBottomItem(
    tab: DashboardTab,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val label = when(tab) {
        DashboardTab.Home -> "Home"
        DashboardTab.Practice -> "Practice"
        DashboardTab.Reports -> "Reports"
        DashboardTab.Explore -> "Explore"
        DashboardTab.Profile -> "Profile"

    }

    val icon = when(tab) {
        DashboardTab.Home -> Icons.Rounded.Home
        DashboardTab.Practice -> Icons.Rounded.TrackChanges
        DashboardTab.Reports -> Icons.Rounded.BarChart
        DashboardTab.Explore -> Icons.Rounded.Explore
        DashboardTab.Profile -> Icons.Rounded.Person

    }

    val activeColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

    val transition = updateTransition(targetState = isSelected, label = "tabTransition")

    val scale by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 200, easing = EaseOut) },
        label = "itemScale"
    ) {state ->  if (state) 1.0f else 0.9f}

    val blobAlpha by transition.animateFloat(
        label = "blobAlpha"
    ) { state -> if (state) 1f else 0f }

    val labelColor by transition.animateColor(
        label = "labelColor"
    ) { state -> if (state) activeColor else inactiveColor }

    Column(
        modifier = Modifier
            .width(64.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .graphicsLayer{
                scaleX = scale
                scaleY = scale
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp, 44.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(width = 56.dp, height = 44.dp)
                    .graphicsLayer {
                        alpha = blobAlpha
                        scaleX = if (isSelected) 1f else 0.7f
                        scaleY = if (isSelected) 1f else 0.7f
                    }
                    .shadow(
                        elevation = if (isSelected) 10.dp else 0.dp,
                        shape = RoundedCornerShape(18.dp),
                        spotColor = activeColor.copy(alpha = 0.4f)
                    )
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(secondaryColor, activeColor)
                        ),
                        shape = RoundedCornerShape(18.dp)
                    )
            )
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) onPrimaryColor else inactiveColor,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            ),
            color = labelColor
        )
        Box(
            modifier = Modifier
                .size(4.dp)
                .graphicsLayer {
                    alpha = blobAlpha
                    scaleX = blobAlpha
                }
                .background(activeColor, CircleShape)
        )
    }
}

