package com.example.preppilot.presentation.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preppilot.presentation.theme.PrepPilotSuccess
import com.example.preppilot.presentation.theme.PrepPilotWarning

@Composable
fun DashboardHeader(
    userName: String,
    @DrawableRes avatarRes: Int,
    modifier: Modifier = Modifier,
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (userName.isBlank()) "Hello!" else "Hello, $userName! 👋",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Ready to ace your interviews?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                IconButton(onClick = onNotificationClick) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(8.dp),
                    shape = CircleShape,
                    color = Color(0xFF6B4EFF)
                ) {}
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier
                    .size(52.dp)
                    .clickable(onClick = onProfileClick),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            ) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "Profile photo",
                    modifier = Modifier.padding(2.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}


@Composable
fun DashboardSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null) {
            Text(
                text = actionText,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onActionClick)
            )
        }
    }
}

@Composable
fun DashboardProgressSummaryCard(
    summary: DashboardProgressSummaryUi,
    modifier: Modifier = Modifier,
    onViewAllClick: () -> Unit = {}
) {
    DashboardCard(modifier = modifier) {
        DashboardSectionHeader(
            title = "Your Progress",
            actionText = "View all",
            onActionClick = onViewAllClick
        )

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DashboardProgressItem(
                value = summary.totalInterviews.toString(),
                label = "Interviews",
                icon = Icons.AutoMirrored.Rounded.Assignment,
                accentColor = MaterialTheme.colorScheme.primary
            )
            DashboardDivider()
            DashboardProgressItem(
                value = "${summary.averageScore}%",
                label = "Avg. Score",
                icon = Icons.AutoMirrored.Rounded.TrendingUp,
                accentColor = Color(0xFF22C55E)
            )
            DashboardDivider()
            DashboardProgressItem(
                value = summary.skillsImproved.toString(),
                label = "Skills Improved",
                icon = Icons.Rounded.TrackChanges,
                accentColor = Color(0xFF3B82F6)
            )
            DashboardDivider()
            DashboardProgressItem(
                value = summary.dayStreak.toString(),
                label = "Day Streak",
                icon = Icons.Rounded.Whatshot,
                accentColor = Color(0xFFFFB547)
            )
        }
    }
}

@Composable
fun DashboardEmptyHeroCard(
    @DrawableRes illustrationRes: Int,
    onStartInterviewClick: () -> Unit,
    onExplorePracticeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardCard(modifier = modifier) {
        Image(
            painter = painterResource(id = illustrationRes),
            contentDescription = "Start interview illustration",
            modifier = Modifier
                .fillMaxWidth()
                .height(245.dp),
            contentScale = ContentScale.Fit
        )

        Text(
            text = "Ready to start?",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "You haven't taken any mock interviews yet. Let's change that and start your journey towards success!",
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(26.dp))

        DashboardGradientButton(
            text = "Start Your First Interview",
            icon = Icons.Rounded.RocketLaunch,
            onClick = onStartInterviewClick
        )
        Spacer(modifier = Modifier.height(12.dp))
        DashboardOutlinedActionButton(
            text = "Explore Practice Modes",
            icon = Icons.Rounded.Explore,
            onClick = onExplorePracticeClick
        )
    }
}


@Composable
fun DashboardTipsCard(
    tips: List<DashboardTipUi>,
    modifier: Modifier = Modifier,
    onViewAllClick: () -> Unit = {}
) {
    DashboardCard(modifier = modifier) {
        DashboardSectionHeader(
            title = "Tips for You",
            actionText = "View all",
            onActionClick = onViewAllClick
        )
        Spacer(modifier = Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            tips.forEach { tip ->
                DashboardTipRow(tip = tip)
            }
        }
    }
}

@Composable
fun DashboardMetricCard(
    metric: DashboardMetricUi,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp) // Slightly tighter padding
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DashboardIconTile(
                    icon = metric.icon,
                    accentColor = metric.accentColor,
                    modifier = Modifier.size(36.dp) // Smaller icon tile
                )
                if (metric.trendText != null) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = metric.title,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), // Smaller font
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = metric.value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp), // Adjusted size
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (metric.trendText != null || metric.subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = metric.trendText ?: metric.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), // Smaller font
                    color = if (metric.trendText != null) Color(0xFF22C55E) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


@Composable
fun DashboardRecommendedPracticeCard(
    recommendedPractice: DashboardRecommendedPracticeUi,
    modifier: Modifier = Modifier,
    onStartPracticeClick: () -> Unit
) {
    DashboardCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardIconTile(
                icon = Icons.Rounded.RocketLaunch,
                accentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Recommended Practice",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = recommendedPractice.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = recommendedPractice.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onStartPracticeClick,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Text(
                    text = recommendedPractice.actionText,
                    style = MaterialTheme.typography.labelLarge
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun DashboardProgressChartCard(
    points: List<DashboardProgressPointUi>,
    weeklySummary: DashboardWeeklySummaryUi?,
    modifier: Modifier = Modifier
) {
    DashboardCard(modifier = modifier) {
        DashboardSectionHeader(
            title = "Your Progress",
            actionText = "This Week"
        )
        Spacer(modifier = Modifier.height(18.dp))
        DashboardLineChart(
            points = points,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        )
        if (weeklySummary != null) {
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DashboardSummaryColumn(weeklySummary.bestScore, weeklySummary.bestScoreSubtitle)
                    DashboardDivider()
                    DashboardSummaryColumn(weeklySummary.interviewsThisWeek, weeklySummary.interviewsThisWeekSubtitle)
                    DashboardDivider()
                    DashboardSummaryColumn(weeklySummary.consistency, weeklySummary.consistencySubtitle)
                }
            }
        }
    }
}


@Composable
fun DashboardSkillScoreCard(
    skillScores: List<DashboardSkillScoreUi>,
    modifier: Modifier = Modifier,
    onViewDetailsClick: () -> Unit = {}
) {
    DashboardCard(modifier = modifier) {
        Text(
            text = "Skill-wise Score",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(18.dp))
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            skillScores.forEach { skill ->
                DashboardSkillScoreRow(skill = skill)
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        DashboardOutlinedActionButton(
            text = "View Progress Details",
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            onClick = onViewDetailsClick
        )
    }
}

@Composable
fun DashboardWeakTopicsCard(
    weakTopics: List<DashboardWeakTopicUi>,
    modifier: Modifier = Modifier,
    onViewAllClick: () -> Unit = {}
) {
    DashboardCard(modifier = modifier) {
        Text(
            text = "Weak Topics",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            weakTopics.forEach { topic ->
                DashboardWeakTopicRow(topic = topic)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        DashboardOutlinedActionButton(
            text = "View All Weak Topics",
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            onClick = onViewAllClick
        )
    }
}


@Composable
fun DashboardRecentReportsCard(
    reports: List<DashboardInterviewReportUi>,
    modifier: Modifier = Modifier,
    onViewAllClick: () -> Unit = {},
    onReportClick: (DashboardInterviewReportUi) -> Unit = {}
) {
    DashboardCard(modifier = modifier) {
        DashboardSectionHeader(
            title = "Recent Interview Reports",
            actionText = "View All",
            onActionClick = onViewAllClick
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            reports.forEach { report ->
                DashboardReportRow(
                    report = report,
                    onClick = { onReportClick(report) }
                )
            }
        }
    }
}

@Composable
fun DashboardAiCoachCard(
    modifier: Modifier = Modifier,
    onViewStudyPlanClick: () -> Unit = {}
) {
    DashboardCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.RocketLaunch, // Using a suitable icon
                contentDescription = null,
                tint = Color(0xFF8B5CF6),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI Coach Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Personalized plan to help you improve faster",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "View Study Plan >",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = onViewStudyPlanClick)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Focus This Week",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                AiCoachTopicRow("Coroutines", "High Priority", Color(0xFF8B5CF6))
                AiCoachTopicRow("System Design", "High Priority", Color(0xFFFF7A3D))
                AiCoachTopicRow("Communication", "Medium Priority", Color(0xFF22C55E))
            }

            Column(modifier = Modifier.weight(1.2f)) {
                Text(
                    text = "Why These Topics?",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                AiCoachReasonRow(
                    "Coroutines",
                    "Frequently asked in interviews",
                    Icons.AutoMirrored.Rounded.Assignment,
                    Color(0xFF8B5CF6)
                )
                AiCoachReasonRow(
                    "System Design",
                    "Your weakest scoring area",
                    Icons.Rounded.BarChart,
                    Color(0xFFFF7A3D)
                )
                AiCoachReasonRow(
                    "Communication",
                    "Improve clarity & confidence",
                    Icons.Rounded.Explore,
                    Color(0xFF22C55E)
                )
            }
        }
    }
}

@Composable
private fun AiCoachTopicRow(topic: String, priority: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = topic,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Surface(
            color = color.copy(alpha = 0.1f),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text(
                text = priority,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AiCoachReasonRow(topic: String, reason: String, icon: ImageVector, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(32.dp),
            shape = RoundedCornerShape(8.dp),
            color = color.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = topic,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = reason,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DashboardBottomBar(
    selectedTab: DashboardTab,
    onTabClick: (DashboardTab) -> Unit,
    modifier: Modifier = Modifier
){
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.10f))
    ) {
        NavigationBar(
            contentColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            DashboardTab.entries.forEach { tab ->
                NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = {onTabClick(tab)},
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun DashboardCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(22.dp),
    content: @Composable ColumnScope. () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.10f))
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
private fun DashboardProgressItem(
    value: String,
    label: String,
    icon: ImageVector,
    accentColor: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = accentColor.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(23.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DashboardTipRow(
    tip: DashboardTipUi
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DashboardIconTile(
            icon = tip.icon,
            accentColor = tip.accentColor,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tip.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = tip.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
private fun DashboardLineChart(
    points: List<DashboardProgressPointUi>,
    modifier: Modifier = Modifier
) {
    val chartPoints = if (points.isEmpty()) {
        listOf(
            DashboardProgressPointUi("Mon", 20),
            DashboardProgressPointUi("Tue", 32),
            DashboardProgressPointUi("Wed", 28),
            DashboardProgressPointUi("Thu", 58),
            DashboardProgressPointUi("Fri", 50),
            DashboardProgressPointUi("Sat", 76),
            DashboardProgressPointUi("Sun", 68)
        )
    }else {
        points
    }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val horizontalStep = size.width / (chartPoints.lastIndex.coerceAtLeast(1))
            val normalizedPoints = chartPoints.mapIndexed { index, point ->
                Offset(
                    x = index * horizontalStep,
                    y = size.height - (point.score.coerceIn(0, 100) / 100f * size.height)
                )
            }

            val path = Path().apply {
                normalizedPoints.forEachIndexed { index, offset ->
                    if (index == 0) moveTo(offset.x, offset.y) else lineTo(offset.x, offset.y)
                }
            }
            drawPath(
                path = path,
                color = Color(0xFF6B4EFF),
                style = Stroke(width = 5f, cap = StrokeCap.Round)
            )

            normalizedPoints.forEach { offset ->
                drawCircle(
                    color = Color(0xFF6B4EFF),
                    radius = 7f,
                    center = offset
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            chartPoints.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}


@Composable
private fun DashboardSkillScoreRow(skill: DashboardSkillScoreUi) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = skill.skillName,
            modifier = Modifier.weight(1.3f), // More weight to text
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), // Tighter font
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(4.dp) // Thinner progress bar
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = CircleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(skill.score.coerceIn(0, 100) / 100f)
                    .height(4.dp)
                    .background(skill.accentColor, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "${skill.score}%",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DashboardWeakTopicRow(topic: DashboardWeakTopicUi) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DashboardIconTile(
            icon = Icons.Rounded.TrackChanges,
            accentColor = Color(0xFFFF6B6B),
            modifier = Modifier.size(36.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Score: ${topic.score}%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun DashboardReportRow(
    report: DashboardInterviewReportUi,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DashboardIconTile(
            icon = Icons.Rounded.BarChart,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = report.title,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${report.date} • ${report.duration}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${report.score}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = reportStatusColor(report.score)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = reportStatusColor(report.score).copy(alpha = 0.12f)
            ) {
                Text(
                    text = report.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                    color = reportStatusColor(report.score)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DashboardIconTile(
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.13f)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
private fun DashboardGradientButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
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
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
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
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
@Composable
private fun DashboardOutlinedActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DashboardSummaryColumn(
    value: String,
    subtitle: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DashboardDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(68.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
    )
}

private val DashboardTab.label: String
    get() = when (this) {
        DashboardTab.Home -> "Home"
        DashboardTab.Practice -> "Practice"
        DashboardTab.Reports -> "Reports"
        DashboardTab.Explore -> "Explore"
        DashboardTab.Profile -> "Profile"
    }

private val DashboardTab.icon: ImageVector
    get() = when(this) {
        DashboardTab.Home -> Icons.Rounded.Home
        DashboardTab.Practice -> Icons.Rounded.TrackChanges
        DashboardTab.Reports -> Icons.Rounded.BarChart
        DashboardTab.Explore -> Icons.Rounded.Explore
        DashboardTab.Profile -> Icons.Rounded.Person
    }


private fun reportStatusColor(score: Int): Color {
    return when {
        score >= 75 -> PrepPilotSuccess
        score >= 55 -> PrepPilotWarning
        else -> Color(0xFFFF5B5B)
    }
}
