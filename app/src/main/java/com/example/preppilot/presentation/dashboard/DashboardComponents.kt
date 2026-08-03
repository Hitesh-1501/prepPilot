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
    showMenu: Boolean = false,
    onMenuClick: () -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showMenu) {
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Box {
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
                        .size(9.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary
                ) {}
            }

            Spacer(modifier = Modifier.width(12.dp))

            Surface(
                modifier = Modifier
                    .size(58.dp)
                    .clickable(onClick = onProfileClick),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
            ) {
                Image(
                    painter = painterResource(id = avatarRes),
                    contentDescription = "Profile photo",
                    modifier = Modifier.padding(4.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))


        Text(
            text = if (userName.isBlank()) "Hello!" else "Hello, $userName! 👋",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Ready to ace your interviews?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null) {
            Text(
                text = actionText,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleSmall,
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
    DashboardCard(
        modifier = modifier,
        contentPadding = PaddingValues(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DashboardIconTile(
                icon = metric.icon,
                accentColor = metric.accentColor,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = metric.title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = metric.value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = metric.trendText ?: metric.subtitle,
                    style = MaterialTheme.typography.bodySmall,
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
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Recommended Practice",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = recommendedPractice.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = recommendedPractice.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Button(
                onClick = onStartPracticeClick,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(text = recommendedPractice.actionText)
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null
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
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Medium
        )
        Box(
            modifier = Modifier
                .weight(1.2f)
                .height(6.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = CircleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(skill.score.coerceIn(0, 100) / 100f)
                    .height(6.dp)
                    .background(skill.accentColor, CircleShape)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "${skill.score}%",
            style = MaterialTheme.typography.bodyMedium,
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
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DashboardIconTile(
            icon = Icons.Rounded.TrackChanges,
            accentColor = Color(0xFFFF6B6B),
            modifier = Modifier.size(50.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = topic.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Score: ${topic.score}%",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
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
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = report.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.date} • ${report.duration}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = CircleShape,
            color = reportStatusColor(report.score).copy(alpha = 0.16f)
        ) {
            Text(
                text = "${report.score}%",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                style = MaterialTheme.typography.labelMedium,
                color = reportStatusColor(report.score),
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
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
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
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
