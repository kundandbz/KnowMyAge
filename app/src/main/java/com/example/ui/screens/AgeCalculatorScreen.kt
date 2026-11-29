package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.R
import com.example.data.ToolRoutes
import com.example.domain.AgeCalculatorEngine
import com.example.domain.ChronologicalAgeResult
import com.example.domain.SimpleDate
import com.example.ui.AgeUiState
import com.example.ui.components.DatePickerFieldCard
import com.example.ui.components.KNOWMYAGE_WEB_URL
import com.example.ui.components.MetricStatCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.WebsiteBannerCard
import com.example.ui.components.openWebsiteUrl
import com.example.ui.components.sharePlainText
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

@Immutable
private data class QuickPeopleTool(
    val title: String,
    val badge: String,
    val icon: ImageVector,
    val route: String
)

private val PEOPLE_QUICK_TOOLS = listOf(
    QuickPeopleTool("Age Difference", "COMPARE", Icons.AutoMirrored.Rounded.CompareArrows, ToolRoutes.TOOL_AGE_DIFF),
    QuickPeopleTool("Korean Age", "CULTURAL", Icons.Rounded.Translate, ToolRoutes.TOOL_KOREAN_AGE),
    QuickPeopleTool("Heart & Metabolic", "BIOMETRIC", Icons.Rounded.Favorite, ToolRoutes.TOOL_HEART_METABOLIC),
    QuickPeopleTool("Preemie Adjusted", "PEDIATRIC", Icons.Rounded.ChildCare, ToolRoutes.TOOL_PREEMIE),
    QuickPeopleTool("Grade Level", "ACADEMIC", Icons.Rounded.School, ToolRoutes.TOOL_GRADE_LEVEL)
)

@Composable
fun AgeCalculatorScreen(
    uiState: AgeUiState,
    onBirthDateChange: (SimpleDate) -> Unit,
    onTargetDateChange: (SimpleDate) -> Unit,
    onResetTargetToday: () -> Unit,
    onDayRolledOver: () -> Unit,
    onNavigateToTool: (String) -> Unit,
    onOpenPrivacySheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val result = uiState.result
    val semantic = LocalSemanticColors.current

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Date Pickers Row
            item(key = "date_pickers") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DatePickerFieldCard(
                            label = "Date of Birth",
                            date = uiState.birthDate,
                            subtitle = result.bornWeekday,
                            onDateSelected = onBirthDateChange,
                            modifier = Modifier.weight(1f),
                            testTagName = "birth_date_picker"
                        )
                        DatePickerFieldCard(
                            label = "Age As Of",
                            date = uiState.targetDate,
                            subtitle = if (uiState.useTodayAsTarget) "Live Today" else "Custom Date",
                            onDateSelected = onTargetDateChange,
                            modifier = Modifier.weight(1f),
                            testTagName = "target_date_picker"
                        )
                    }
                    if (!uiState.useTodayAsTarget) {
                        AssistChip(
                            onClick = onResetTargetToday,
                            label = { Text("Reset to Live Today") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Reset to today",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("reset_today_chip")
                        )
                    }
                }
            }

            // 2. Hero Live Chronometer Card
            item(key = "hero_card") {
                HeroChronometerCard(
                    birthDate = uiState.birthDate,
                    result = result,
                    isLiveTarget = uiState.useTodayAsTarget,
                    onDayRolledOver = onDayRolledOver,
                    onShareClick = {
                        val shareBody = buildString {
                            appendLine("KnowMyAge Milestone Summary")
                            appendLine("Born: ${uiState.birthDate.formatFullWithWeekday()}")
                            appendLine("Exact Age: ${result.years} years, ${result.months} months, ${result.days} days")
                            appendLine("Total Days Lived: ${AgeCalculatorEngine.formatNumber(result.totalDays)}")
                            appendLine("Estimated Heartbeats: ${AgeCalculatorEngine.formatNumber(result.heartbeatsEstimate)}")
                            appendLine("Next Birthday: in ${result.daysUntilNextBirthday} days (${result.nextBirthdayDate.formatMedium()})")
                            appendLine("Zodiac: ${result.westernZodiac.sign} • Year of the ${result.chineseZodiac.element} ${result.chineseZodiac.animal}")
                            append("Calculated with KnowMyAge (https://www.knowmyage.com/)")
                        }
                        sharePlainText(context, "My KnowMyAge Life Statistics", shareBody)
                    }
                )
            }

            if (!result.isValid) {
                item(key = "invalid_banner") {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = semantic.alertContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Target date is earlier than the selected birth date. Pick a date on or after ${uiState.birthDate.formatMedium()}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = semantic.onAlertContainer,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                // 3. Next Birthday & Half-Birthday Countdown Card
                item(key = "birthday_countdown") {
                    BirthdayCountdownCard(result = result)
                }

                // 4. Quick People & Health Calculators Strip
                item(key = "quick_tools") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "People & Health Tools",
                            subtitle = "Specialized human calculators from KnowMyAge",
                            badge = "5 TOOLS"
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(PEOPLE_QUICK_TOOLS, key = { it.route }) { tool ->
                                Surface(
                                    modifier = Modifier
                                        .width(162.dp)
                                        .minimumInteractiveComponentSize()
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable { onNavigateToTool(tool.route) }
                                        .testTag("quick_tool_${tool.route}"),
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
                                    border = BorderStroke(1.dp, semantic.cardBorder)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = tool.icon,
                                                    contentDescription = tool.title,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Text(
                                                text = tool.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(11.dp))
                                        Text(
                                            text = tool.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Human Life Statistics Grid
                item(key = "stats_header") {
                    SectionHeader(
                        title = "Human Life Statistics",
                        subtitle = "Biological, chronological & orbital metrics",
                        badge = "PRECISION"
                    )
                }

                item(key = "stats_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Total Days",
                                value = AgeCalculatorEngine.formatNumber(result.totalDays),
                                caption = "${AgeCalculatorEngine.formatNumber(result.totalWeeks)} weeks",
                                icon = Icons.Rounded.CalendarToday,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricStatCard(
                                label = "Total Months",
                                value = AgeCalculatorEngine.formatNumber(result.totalMonths),
                                caption = "${result.leapYearsLived} leap days lived",
                                icon = Icons.Rounded.DateRange,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Total Hours",
                                value = AgeCalculatorEngine.formatNumber(result.totalHours),
                                caption = "${AgeCalculatorEngine.formatNumber(result.totalMinutes)} mins",
                                icon = Icons.Rounded.Schedule,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricStatCard(
                                label = "Heartbeats",
                                value = formatCompactMillions(result.heartbeatsEstimate),
                                caption = "~72 bpm baseline",
                                icon = Icons.Rounded.Favorite,
                                accentColor = semantic.alert,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Breaths Taken",
                                value = formatCompactMillions(result.breathsEstimate),
                                caption = "~16 breaths / min",
                                icon = Icons.Rounded.Air,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricStatCard(
                                label = "Time Slept",
                                value = "${String.format(Locale.US, "%.1f", result.yearsSleptEstimate)} yrs",
                                caption = "Est. 8 hrs / night",
                                icon = Icons.Rounded.Bedtime,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MetricStatCard(
                                label = "Solar Orbit",
                                value = formatCompactBillionsKm(result.earthOrbitKm),
                                caption = "Traveled around Sun",
                                icon = Icons.Rounded.Public,
                                accentColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricStatCard(
                                label = "Full Moons",
                                value = AgeCalculatorEngine.formatNumber(result.fullMoonsWitnessed.toLong()),
                                caption = "${formatCompactMillions(result.blinksEstimate)} blinks",
                                icon = Icons.Rounded.NightsStay,
                                accentColor = semantic.caution,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 6. Identity & Cultural Profile Card
                item(key = "profile_card") {
                    ProfileAttributesCard(result = result)
                }

                // 7. Web Version Banner & Zero-Permission Privacy Assurance Footer
                item(key = "web_and_privacy") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        WebsiteBannerCard(
                            title = "Visit KnowMyAge Web Version",
                            subtitle = "Open full desktop & mobile calculators in your browser",
                            onClick = { openWebsiteUrl(context, KNOWMYAGE_WEB_URL) },
                            testTagName = "age_screen_website_card"
                        )
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = if (semantic.isDark) 0.dp else 1.dp,
                            border = BorderStroke(1.dp, semantic.safe.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable(onClick = onOpenPrivacySheet)
                                .testTag("privacy_assurance_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(semantic.safeContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = "Zero permissions required",
                                        tint = semantic.onSafeContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Zero Permissions • 100% On-Device",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "No permissions requested. Tap to inspect our privacy & permission promise.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = "View privacy details",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroChronometerCard(
    birthDate: SimpleDate,
    result: ChronologicalAgeResult,
    isLiveTarget: Boolean,
    onDayRolledOver: () -> Unit,
    onShareClick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    var isTickerPaused by rememberSaveable { mutableStateOf(false) }

    val heroBgBrush = remember(semantic.heroStart, semantic.heroMid, semantic.heroEnd) {
        Brush.verticalGradient(
            colors = listOf(
                semantic.heroStart.copy(alpha = 0.68f),
                semantic.heroMid.copy(alpha = 0.84f),
                semantic.heroEnd.copy(alpha = 0.96f)
            )
        )
    }
    val topSheenBrush = remember(primaryColor, semantic.heroAccent, tertiaryColor) {
        Brush.horizontalGradient(
            colors = listOf(primaryColor, semantic.heroAccent, tertiaryColor)
        )
    }

    val liveTickActive = isLiveTarget && result.isValid && !isTickerPaused

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_age_card"),
        shape = MaterialTheme.shapes.extraLarge,
        color = semantic.heroStart,
        shadowElevation = if (semantic.isDark) 2.dp else 6.dp,
        border = BorderStroke(1.dp, semantic.heroBorder.copy(alpha = 0.65f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_chronometer),
                contentDescription = "Precision chronometer dial banner",
                contentScale = ContentScale.Crop,
                alpha = 0.34f,
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(heroBgBrush)
                    .drawBehind {
                        // Lightweight GPU radial atmospheric glow behind primary readout
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    primaryColor.copy(alpha = 0.22f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.42f),
                                radius = size.width * 0.52f
                            ),
                            radius = size.width * 0.52f,
                            center = Offset(size.width * 0.22f, size.height * 0.42f)
                        )
                    }
            )
            // Precision luminous top trim
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(topSheenBrush)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val statusTint = when {
                        !result.isValid -> semantic.alert
                        !isLiveTarget -> semantic.heroOnSurface.copy(alpha = 0.85f)
                        isTickerPaused -> semantic.caution
                        else -> semantic.heroAccent
                    }
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = statusTint.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, statusTint.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .then(
                                if (isLiveTarget && result.isValid) {
                                    Modifier.clickable { isTickerPaused = !isTickerPaused }
                                } else {
                                    Modifier
                                }
                            )
                            .testTag("hero_live_mode_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isLiveTarget && result.isValid) {
                                Icon(
                                    imageVector = if (isTickerPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                    contentDescription = if (isTickerPaused) "Resume live clock" else "Pause live clock for eco mode",
                                    tint = statusTint,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = when {
                                    !result.isValid -> "INVALID DATE RANGE"
                                    !isLiveTarget -> "SNAPSHOT MODE"
                                    isTickerPaused -> "ECO PAUSED • TAP TO RESUME"
                                    else -> "LIVE CHRONOMETER"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = statusTint
                            )
                        }
                    }
                    if (result.isValid) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                        ) {
                            IconButton(
                                onClick = onShareClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("share_age_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share milestone summary",
                                    tint = semantic.heroOnSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Swiss-Chronograph Years | Months | Days Readout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    HeroTimeUnit(value = result.years.toString(), label = "YEARS", primary = true)
                    Box(
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .width(1.dp)
                            .height(34.dp)
                            .background(Color.White.copy(alpha = 0.16f))
                    )
                    HeroTimeUnit(value = result.months.toString(), label = "MONTHS", primary = false)
                    Box(
                        modifier = Modifier
                            .padding(bottom = 14.dp)
                            .width(1.dp)
                            .height(34.dp)
                            .background(Color.White.copy(alpha = 0.16f))
                    )
                    HeroTimeUnit(value = result.days.toString(), label = "DAYS", primary = false)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Zero-allocation isolated 1-second ticker bar (auto-pauses in background / other tabs / eco mode)
                HeroLiveTickerBar(
                    totalDays = result.totalDays,
                    isLive = liveTickActive,
                    isSnapshot = !isLiveTarget || !result.isValid,
                    onDayRolledOver = onDayRolledOver
                )

                Spacer(modifier = Modifier.height(11.dp))
                Text(
                    text = "Born on a ${result.bornWeekday} • ${birthDate.formatMedium()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.heroOnSurface.copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
private fun HeroLiveTickerBar(
    totalDays: Long,
    isLive: Boolean,
    isSnapshot: Boolean,
    onDayRolledOver: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val calendar = remember { Calendar.getInstance() }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(isLive, lifecycleOwner) {
        if (!isLive) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            calendar.timeInMillis = System.currentTimeMillis()
            var lastDayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
            while (true) {
                val now = System.currentTimeMillis()
                nowMillis = now
                calendar.timeInMillis = now
                val currentDayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
                if (currentDayOfYear != lastDayOfYear) {
                    lastDayOfYear = currentDayOfYear
                    onDayRolledOver()
                }
                val msUntilNextSecond = 1000L - (now % 1000L)
                delay(msUntilNextSecond.coerceIn(100L, 1000L))
            }
        }
    }

    val (hours, minutes, seconds) = if (!isSnapshot) {
        calendar.timeInMillis = nowMillis
        Triple(
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            calendar.get(Calendar.SECOND)
        )
    } else {
        Triple(0, 0, 0)
    }

    val totalSeconds = (totalDays * 86_400L) + (hours * 3600L) + (minutes * 60L) + seconds

    Surface(
        shape = MaterialTheme.shapes.small,
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontFeatureSettings = "tnum",
                    letterSpacing = 1.4.sp
                ),
                color = if (isLive) semantic.heroAccent else semantic.heroOnSurface.copy(alpha = 0.72f)
            )
            Text(
                text = "${AgeCalculatorEngine.formatNumber(totalSeconds)} sec lived",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = semantic.heroOnSurface.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun HeroTimeUnit(value: String, label: String, primary: Boolean) {
    val semantic = LocalSemanticColors.current
    Column {
        Text(
            text = value,
            style = if (primary) {
                MaterialTheme.typography.displayLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontFeatureSettings = "tnum"
                )
            } else {
                MaterialTheme.typography.displayMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontFeatureSettings = "tnum"
                )
            },
            color = if (primary) semantic.heroOnSurface else semantic.heroOnSurface.copy(alpha = 0.88f)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.heroOnSurface.copy(alpha = 0.65f)
        )
    }
}

@Composable
private fun BirthdayCountdownCard(result: ChronologicalAgeResult) {
    val semantic = LocalSemanticColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val ringBrush = remember(primaryColor, secondaryColor) {
        Brush.sweepGradient(colors = listOf(primaryColor, secondaryColor, primaryColor))
    }

    val animatedProgress by animateFloatAsState(
        targetValue = result.yearProgressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "birthday_ring_progress"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    drawArc(
                        brush = ringBrush,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = stroke
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(animatedProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "YEAR",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cake,
                        contentDescription = "Next Birthday",
                        tint = primaryColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (result.daysUntilNextBirthday == 0) {
                            "Happy Birthday Today!"
                        } else {
                            "Next Birthday in ${result.daysUntilNextBirthday} days"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Turns ${result.years + 1} on ${result.nextBirthdayWeekday}, ${result.nextBirthdayDate.formatMedium()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = secondaryColor.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Half-Birthday: ${result.halfBirthdayDate.formatMedium()} (${result.daysUntilHalfBirthday}d)",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileAttributesCard(result: ChronologicalAgeResult) {
    val semantic = LocalSemanticColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Birth profile",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Zodiac, Generation & Cultural Profile",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileTile(
                    label = "WESTERN ZODIAC",
                    value = result.westernZodiac.sign,
                    sub = "${result.westernZodiac.element} • ${result.westernZodiac.dateRange}",
                    modifier = Modifier.weight(1f)
                )
                ProfileTile(
                    label = "CHINESE ZODIAC",
                    value = result.chineseZodiac.animal,
                    sub = "${result.chineseZodiac.element} Element",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileTile(
                    label = "GENERATION",
                    value = result.generation.name,
                    sub = result.generation.span,
                    modifier = Modifier.weight(1f)
                )
                ProfileTile(
                    label = "BIRTHSTONE & KOREAN",
                    value = result.birthstone,
                    sub = "Korean Trad. Age: ${result.koreanTraditionalAge}",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileTile(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatCompactMillions(value: Long): String {
    return when {
        value >= 1_000_000_000L -> String.format(Locale.US, "%.2fB", value / 1_000_000_000.0)
        value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
        else -> AgeCalculatorEngine.formatNumber(value)
    }
}

private fun formatCompactBillionsKm(km: Long): String {
    return when {
        km >= 1_000_000_000L -> String.format(Locale.US, "%.2fB km", km / 1_000_000_000.0)
        km >= 1_000_000L -> String.format(Locale.US, "%.1fM km", km / 1_000_000.0)
        else -> "${AgeCalculatorEngine.formatNumber(km)} km"
    }
}
