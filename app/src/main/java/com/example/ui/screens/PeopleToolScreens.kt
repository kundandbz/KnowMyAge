package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AgeCalculatorEngine
import com.example.domain.SimpleDate
import com.example.ui.components.DatePickerFieldCard
import com.example.ui.components.MetricStatCard
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PeopleToolScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    val semantic = LocalSemanticColors.current
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    title = {
                        Column {
                            Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                            Text(
                                subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("tool_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Navigate back"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                HorizontalDivider(thickness = 1.dp, color = semantic.cardBorder.copy(alpha = 0.75f))
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { content() }
            }
        }
    }
}

@Composable
fun AgeDifferenceScreen(
    initialFirstDate: SimpleDate,
    onBack: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    var date1 by remember { mutableStateOf(initialFirstDate) }
    var date2 by remember { mutableStateOf(SimpleDate(1998, 10, 22)) }
    val diff = remember(date1, date2) { AgeCalculatorEngine.calculateAgeDifference(date1, date2) }

    PeopleToolScaffold(
        title = "Age Difference",
        subtitle = "Exact chronological span between two dates",
        onBack = onBack
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DatePickerFieldCard(
                label = "Person 1 Birthdate",
                date = date1,
                subtitle = date1.dayOfWeekName(),
                onDateSelected = { date1 = it },
                testTagName = "diff_date_1"
            )
            DatePickerFieldCard(
                label = "Person 2 Birthdate",
                date = date2,
                subtitle = date2.dayOfWeekName(),
                onDateSelected = { date2 = it },
                testTagName = "diff_date_2"
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = diff.olderLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${diff.years}y ${diff.months}m ${diff.days}d",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Exact calendar age gap",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard(
                    label = "Total Days",
                    value = AgeCalculatorEngine.formatNumber(diff.totalDays),
                    icon = Icons.AutoMirrored.Rounded.CompareArrows,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    label = "Total Weeks",
                    value = AgeCalculatorEngine.formatNumber(diff.totalWeeks),
                    icon = Icons.AutoMirrored.Rounded.CompareArrows,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard(
                    label = "Total Months",
                    value = AgeCalculatorEngine.formatNumber(diff.totalMonths),
                    icon = Icons.AutoMirrored.Rounded.CompareArrows,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    label = "Total Hours",
                    value = AgeCalculatorEngine.formatNumber(diff.totalHours),
                    icon = Icons.AutoMirrored.Rounded.CompareArrows,
                    accentColor = semantic.safe,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun KoreanAgeScreen(
    initialBirthDate: SimpleDate,
    onBack: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    var dob by remember { mutableStateOf(initialBirthDate) }
    val today = remember { SimpleDate.today() }
    val isFuture = dob > today
    val legalAge = remember(dob, today) { if (isFuture) 0 else AgeCalculatorEngine.calculatePeriod(dob, today).first }
    val traditionalKoreanAge = if (isFuture) 0 else (today.year - dob.year + 1).coerceAtLeast(1)
    val yearAge = if (isFuture) 0 else (today.year - dob.year).coerceAtLeast(0)

    PeopleToolScaffold(
        title = "Korean Age Calculator",
        subtitle = "Legal international age vs. traditional Korean systems",
        onBack = onBack
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DatePickerFieldCard(
                label = "Birthdate",
                date = dob,
                onDateSelected = { dob = it },
                testTagName = "korean_dob_picker"
            )

            if (isFuture) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = semantic.alertContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Selected birthdate is in the future. Pick a past birthdate to compute legal and traditional Korean age.",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.onAlertContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard(
                    label = "Legal Age (Man-nai)",
                    value = "$legalAge yrs",
                    caption = "Official since June 2023",
                    icon = Icons.Rounded.Translate,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    label = "Traditional Korean",
                    value = "$traditionalKoreanAge yrs",
                    caption = "Starts at 1 + New Year",
                    icon = Icons.Rounded.Translate,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Year Age (Yeon-nai): $yearAge years", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "South Korea standardized on international legal age (Man-nai) in June 2023. Traditional counting adds 1 year at birth and increments every January 1st, while Year Age (current year − birth year) is still used in select administrative laws.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun HeartMetabolicAgeScreen(
    initialAgeYears: Int,
    onBack: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    var chronoAge by rememberSaveable { mutableIntStateOf(initialAgeYears.coerceIn(18, 90)) }
    var restingHr by rememberSaveable { mutableIntStateOf(68) }
    var exerciseMins by rememberSaveable { mutableIntStateOf(150) }
    var sleepHours by rememberSaveable { mutableFloatStateOf(7.5f) }
    var isSmoker by rememberSaveable { mutableStateOf(false) }

    val result = remember(chronoAge, restingHr, exerciseMins, sleepHours, isSmoker) {
        AgeCalculatorEngine.calculateHeartAndMetabolicAge(
            chronologicalAge = chronoAge,
            restingHeartRate = restingHr,
            weeklyExerciseMinutes = exerciseMins,
            sleepHours = sleepHours,
            smoker = isSmoker
        )
    }

    val badgeColor = when {
        result.deltaYears <= -2 -> semantic.safeContainer to semantic.onSafeContainer
        result.deltaYears <= 2 -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        else -> semantic.cautionContainer to semantic.onCautionContainer
    }

    PeopleToolScaffold(
        title = "Heart & Metabolic Age",
        subtitle = "Biometric cardiovascular & lifestyle estimator",
        onBack = onBack
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = badgeColor.first,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = result.ratingLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeColor.second
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column {
                            Text("HEART AGE", style = MaterialTheme.typography.labelSmall, color = badgeColor.second)
                            Text(
                                "${result.heartAge} yrs",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                                color = badgeColor.second
                            )
                        }
                        Column {
                            Text("METABOLIC AGE", style = MaterialTheme.typography.labelSmall, color = badgeColor.second)
                            Text(
                                "${result.metabolicAge} yrs",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                                color = badgeColor.second
                            )
                        }
                    }
                    Text(
                        text = result.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = badgeColor.second
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SliderRow("Chronological Age", "$chronoAge yrs", chronoAge.toFloat(), 18f..90f) { chronoAge = it.toInt() }
                    SliderRow("Resting Heart Rate", "$restingHr bpm", restingHr.toFloat(), 45f..105f) { restingHr = it.toInt() }
                    SliderRow("Weekly Exercise", "$exerciseMins min", exerciseMins.toFloat(), 0f..360f) { exerciseMins = it.toInt() }
                    SliderRow(
                        "Average Sleep",
                        "${String.format(Locale.US, "%.1f", sleepHours)} hrs",
                        sleepHours,
                        4.5f..10.5f
                    ) { sleepHours = (it * 2f).toInt() / 2f }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Tobacco / Nicotine Use", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = isSmoker,
                            onCheckedChange = { isSmoker = it },
                            modifier = Modifier.testTag("heart_smoker_switch")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PreemieAdjustedAgeScreen(onBack: () -> Unit) {
    val semantic = LocalSemanticColors.current
    val today = remember { SimpleDate.today() }
    val defaultBabyDob = remember(today) {
        val m = if (today.month > 5) today.month - 5 else today.month + 7
        val y = if (today.month > 5) today.year else today.year - 1
        SimpleDate(y, m, minOf(today.day, 28))
    }
    var babyBirthDate by remember { mutableStateOf(defaultBabyDob) }
    var gestationalWeeks by rememberSaveable { mutableIntStateOf(34) }

    val result = remember(babyBirthDate, gestationalWeeks, today) {
        AgeCalculatorEngine.calculatePreemieAdjustedAge(babyBirthDate, gestationalWeeks, today)
    }

    PeopleToolScaffold(
        title = "Preemie Adjusted Age",
        subtitle = "Corrected developmental age for premature infants",
        onBack = onBack
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DatePickerFieldCard(
                label = "Baby's Birth Date",
                date = babyBirthDate,
                onDateSelected = { babyBirthDate = it },
                testTagName = "preemie_dob_picker"
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SliderRow(
                        label = "Gestational Age at Birth",
                        valueText = "$gestationalWeeks weeks (${result.weeksPremature}w early)",
                        value = gestationalWeeks.toFloat(),
                        range = 24f..40f,
                        onChange = { gestationalWeeks = it.toInt() }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricStatCard(
                    label = "Chronological",
                    value = "${result.chronologicalMonths}m ${result.chronologicalDaysRem}d",
                    caption = "${String.format(Locale.US, "%.1f", result.chronologicalWeeks)} weeks",
                    icon = Icons.Rounded.ChildCare,
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                MetricStatCard(
                    label = "Adjusted Age",
                    value = "${result.correctedMonths}m ${result.correctedDaysRem}d",
                    caption = "${String.format(Locale.US, "%.1f", result.correctedWeeks)} weeks",
                    icon = Icons.Rounded.ChildCare,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = result.guidanceNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
fun GradeLevelScreen(onBack: () -> Unit) {
    val semantic = LocalSemanticColors.current
    val today = remember { SimpleDate.today() }
    var studentDob by remember { mutableStateOf(SimpleDate(today.year - 10, 5, 14)) }
    val result = remember(studentDob, today) { AgeCalculatorEngine.calculateGradeLevel(studentDob, today) }

    PeopleToolScaffold(
        title = "Grade Level by Age",
        subtitle = "US K–12 academic grade & graduation estimator",
        onBack = onBack
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DatePickerFieldCard(
                label = "Student Birthdate",
                date = studentDob,
                onDateSelected = { studentDob = it },
                testTagName = "grade_dob_picker"
            )

            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = result.schoolStage.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = result.estimatedGrade,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Current Age: ${result.chronologicalAge} yrs • Expected HS Class of ${result.expectedGraduationYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.School, contentDescription = "Grade note", tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = result.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(
                valueText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.primary
            )
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
