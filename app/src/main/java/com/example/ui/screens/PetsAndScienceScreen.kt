package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.domain.DogSize
import com.example.domain.PetAgeEngine
import com.example.domain.PetSpecies
import com.example.domain.ScienceSpaceEngine
import com.example.domain.SimpleDate
import com.example.domain.TreeSpecies
import com.example.ui.components.DatePickerFieldCard
import com.example.ui.components.MoonPhaseCanvas
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily
import java.util.Locale

@Composable
fun PetsAndScienceScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    selectedSpecies: PetSpecies,
    onSelectSpecies: (PetSpecies) -> Unit,
    selectedScienceToolIndex: Int,
    onSelectScienceToolIndex: (Int) -> Unit,
    userBirthDate: SimpleDate,
    userTotalDaysOld: Long,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Pet Age Lab", "Science & Space")

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "pets_science_header") {
                SectionHeader(
                    title = if (selectedTab == 0) "Pet & Animal Age Lab" else "Science & Space Lab",
                    subtitle = if (selectedTab == 0) {
                        "DNA methylation, AAFP feline curves & exotic lifespans"
                    } else {
                        "Planetary orbits, lunar phases, tree DBH & relativistic physics"
                    },
                    badge = if (selectedTab == 0) "9 SPECIES" else "5 TOOLS"
                )
            }

            item(key = "pets_science_tabs") {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pets_science_tabs")
                ) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                            onClick = { onSelectTab(idx) },
                            selected = selectedTab == idx,
                            modifier = Modifier.testTag("pets_science_tab_$idx")
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            item(key = "pets_science_content") {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                    },
                    label = "pets_science_tab_content"
                ) { tab ->
                    if (tab == 0) {
                        PetAgeLabContent(
                            selectedSpecies = selectedSpecies,
                            onSelectSpecies = onSelectSpecies
                        )
                    } else {
                        ScienceSpaceLabContent(
                            selectedScienceTool = selectedScienceToolIndex,
                            onSelectScienceTool = onSelectScienceToolIndex,
                            userBirthDate = userBirthDate,
                            userTotalDaysOld = userTotalDaysOld
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PetAgeLabContent(
    selectedSpecies: PetSpecies,
    onSelectSpecies: (PetSpecies) -> Unit
) {
    val semantic = LocalSemanticColors.current
    var selectedDogSize by rememberSaveable { mutableStateOf(DogSize.MEDIUM) }
    var reverseMode by rememberSaveable { mutableStateOf(false) }
    var petAgeSlider by rememberSaveable { mutableFloatStateOf(4.0f) }
    var humanAgeSlider by rememberSaveable { mutableFloatStateOf(30.0f) }

    val maxPetRange = when (selectedSpecies) {
        PetSpecies.FISH_BETTA -> 6f
        PetSpecies.RABBIT -> 14f
        PetSpecies.DOG -> 20f
        PetSpecies.CAT -> 24f
        PetSpecies.PARROT_LARGE -> 65f
        PetSpecies.TURTLE -> 45f
        PetSpecies.HORSE -> 35f
        else -> 25f
    }
    val clampedPetAge = petAgeSlider.coerceIn(0.5f, maxPetRange)

    val petResult = remember(selectedSpecies, clampedPetAge, selectedDogSize) {
        PetAgeEngine.calculateHumanYears(selectedSpecies, clampedPetAge.toDouble(), selectedDogSize)
    }
    val reverseYears = remember(selectedSpecies, humanAgeSlider, selectedDogSize) {
        PetAgeEngine.calculateReversePetYears(selectedSpecies, humanAgeSlider.toDouble(), selectedDogSize)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Species selector
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PetSpecies.entries, key = { it.name }) { species ->
                FilterChip(
                    selected = selectedSpecies == species,
                    onClick = {
                        onSelectSpecies(species)
                        val newMax = when (species) {
                            PetSpecies.FISH_BETTA -> 6f
                            PetSpecies.RABBIT -> 14f
                            PetSpecies.DOG -> 20f
                            PetSpecies.CAT -> 24f
                            PetSpecies.PARROT_LARGE -> 65f
                            PetSpecies.TURTLE -> 45f
                            PetSpecies.HORSE -> 35f
                            else -> 25f
                        }
                        if (petAgeSlider > newMax) petAgeSlider = (newMax / 2f).coerceAtLeast(1f)
                    },
                    label = { Text(species.displayName) },
                    modifier = Modifier.testTag("pet_species_${species.name.lowercase()}")
                )
            }
        }

        // Dog Size selector when Dog is selected
        if (selectedSpecies == PetSpecies.DOG) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DogSize.entries, key = { it.name }) { size ->
                    FilterChip(
                        selected = selectedDogSize == size,
                        onClick = { selectedDogSize = size },
                        label = { Text("${size.label} (${size.weightRange})") },
                        modifier = Modifier.testTag("dog_size_${size.name.lowercase()}")
                    )
                }
            }
        }

        // Main Interactive Card
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
            border = BorderStroke(1.dp, semantic.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pets,
                            contentDescription = selectedSpecies.displayName,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = selectedSpecies.displayName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Avg Lifespan: ${selectedSpecies.avgLifespanYears}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Reverse",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Switch(
                            checked = reverseMode,
                            onCheckedChange = { reverseMode = it },
                            modifier = Modifier.testTag("pet_reverse_switch")
                        )
                    }
                }

                if (!reverseMode) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${selectedSpecies.displayName} Chronological Age",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${PetAgeEngine.formatYears(clampedPetAge.toDouble())} years",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = clampedPetAge,
                            onValueChange = { petAgeSlider = (it * 2f).toInt() / 2f },
                            valueRange = 0.5f..maxPetRange,
                            modifier = Modifier.testTag("pet_age_slider")
                        )
                    }

                    // Results Panel
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "HUMAN EQUIVALENT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "${PetAgeEngine.formatYears(petResult.humanEquivalentYears)} yrs",
                                        style = MaterialTheme.typography.displaySmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = petResult.lifeStage.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (petResult.dnaEpigeneticYears != null) {
                                Surface(
                                    shape = MaterialTheme.shapes.small,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "UCSD DNA Epigenetic Clock",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${PetAgeEngine.formatYears(petResult.dnaEpigeneticYears)} human yrs",
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }

                            Text(
                                text = petResult.milestoneNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                } else {
                    // Reverse Mode: Human -> Pet
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Human Age Input",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${humanAgeSlider.toInt()} human yrs",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = humanAgeSlider,
                            onValueChange = { humanAgeSlider = it },
                            valueRange = 5f..95f,
                            modifier = Modifier.testTag("reverse_human_age_slider")
                        )
                    }

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "EQUIVALENT ${selectedSpecies.displayName.uppercase()} AGE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${PetAgeEngine.formatYears(reverseYears)} years old",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "A ${humanAgeSlider.toInt()}-year-old human corresponds to a ${PetAgeEngine.formatYears(reverseYears)}-year-old ${selectedSpecies.displayName.lowercase()}.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }

                Text(
                    text = "Algorithm: ${selectedSpecies.formulaSummary}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ScienceSpaceLabContent(
    selectedScienceTool: Int,
    onSelectScienceTool: (Int) -> Unit,
    userBirthDate: SimpleDate,
    userTotalDaysOld: Long
) {
    val scienceTools = listOf("Planets", "Moon Phase", "Tree DBH", "Time Dilation", "Carbon-14")

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(scienceTools.indices.toList(), key = { it }) { idx ->
                FilterChip(
                    selected = selectedScienceTool == idx,
                    onClick = { onSelectScienceTool(idx) },
                    label = { Text(scienceTools[idx]) },
                    modifier = Modifier.testTag("science_chip_$idx")
                )
            }
        }

        AnimatedContent(
            targetState = selectedScienceTool,
            transitionSpec = {
                fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
            },
            label = "science_tool_content"
        ) { toolIdx ->
            when (toolIdx) {
                0 -> PlanetsAgeCard(userBirthDate = userBirthDate, totalDaysOld = userTotalDaysOld)
                1 -> MoonPhaseCard(userBirthDate = userBirthDate)
                2 -> TreeAgeCard()
                3 -> TimeDilationCard()
                else -> Carbon14Card()
            }
        }
    }
}

@Composable
private fun PlanetsAgeCard(userBirthDate: SimpleDate, totalDaysOld: Long) {
    val semantic = LocalSemanticColors.current
    val planets = remember(totalDaysOld) { ScienceSpaceEngine.calculatePlanetaryAges(totalDaysOld) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = "Age on other planets",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text("Age Across the Solar System", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Synced with DOB ${userBirthDate.formatMedium()} (${AgeCalculatorEngine.formatNumber(totalDaysOld)} Earth days)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            planets.forEach { planet ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = planet.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${planet.tagline} • Next bday in ${AgeCalculatorEngine.formatNumber(planet.daysUntilNextBirthday.toLong())}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${String.format(Locale.US, "%.2f", planet.ageInPlanetYears)} yrs",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MoonPhaseCard(userBirthDate: SimpleDate) {
    val semantic = LocalSemanticColors.current
    var moonDate by remember { mutableStateOf(SimpleDate.today()) }
    val info = remember(moonDate) { ScienceSpaceEngine.calculateMoonPhase(moonDate) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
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
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = "Moon phase tool",
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Text("Moon Age & Synodic Phase", style = MaterialTheme.typography.titleMedium)
            }

            DatePickerFieldCard(
                label = "Observation Date",
                date = moonDate,
                onDateSelected = { moonDate = it },
                testTagName = "moon_date_picker"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { moonDate = SimpleDate.today() },
                    label = { Text("Tonight") }
                )
                AssistChip(
                    onClick = { moonDate = userBirthDate },
                    label = { Text("My Birth Moon") }
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MoonPhaseCanvas(phaseFraction = info.phaseFraction, size = 84.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = info.phaseName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Illumination: ${info.illuminationPercent}%",
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Lunar Age: ${String.format(Locale.US, "%.1f", info.lunarAgeDays)} / 29.5 days",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Next Full: ${String.format(Locale.US, "%.1f", info.daysToFullMoon)}d • New: ${String.format(Locale.US, "%.1f", info.daysToNewMoon)}d",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TreeAgeCard() {
    val semantic = LocalSemanticColors.current
    var species by rememberSaveable { mutableStateOf(TreeSpecies.RED_OAK) }
    var measurementInches by rememberSaveable { mutableFloatStateOf(48f) }
    var isCircumference by rememberSaveable { mutableStateOf(true) }

    val sliderRange = if (isCircumference) 12f..220f else 4f..70f
    val clampedMeasurement = measurementInches.coerceIn(sliderRange.start, sliderRange.endInclusive)

    val result = remember(species, clampedMeasurement, isCircumference) {
        ScienceSpaceEngine.calculateTreeAge(
            measurementValue = clampedMeasurement.toDouble(),
            isCircumference = isCircumference,
            isCentimeters = false,
            species = species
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Eco, contentDescription = "Tree age DBH", tint = semantic.safe)
                Text("Tree Age Calculator (DBH Formula)", style = MaterialTheme.typography.titleMedium)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TreeSpecies.entries, key = { it.name }) { sp ->
                    FilterChip(
                        selected = species == sp,
                        onClick = { species = sp },
                        label = { Text(sp.commonName) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isCircumference) "Circumference at 4.5 ft: ${clampedMeasurement.toInt()}\"" else "Diameter (DBH): ${clampedMeasurement.toInt()}\"",
                    style = MaterialTheme.typography.labelLarge
                )
                AssistChip(
                    onClick = {
                        val nextIsCirc = !isCircumference
                        measurementInches = if (nextIsCirc) {
                            (clampedMeasurement * kotlin.math.PI.toFloat()).coerceIn(12f, 220f)
                        } else {
                            (clampedMeasurement / kotlin.math.PI.toFloat()).coerceIn(4f, 70f)
                        }
                        isCircumference = nextIsCirc
                    },
                    label = { Text(if (isCircumference) "Switch to Diameter" else "Switch to Circumference") },
                    modifier = Modifier.testTag("tree_unit_toggle")
                )
            }

            Slider(
                value = clampedMeasurement,
                onValueChange = { measurementInches = it },
                valueRange = sliderRange,
                modifier = Modifier.testTag("tree_measure_slider")
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = semantic.safeContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ESTIMATED TREE AGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.onSafeContainer
                    )
                    Text(
                        text = "~${result.estimatedYears} years old",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                        color = semantic.onSafeContainer
                    )
                    Text(
                        text = "Likely sprouted around ${result.estimatedPlantYear} • ${result.formulaBreakdown}",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.onSafeContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeDilationCard() {
    val semantic = LocalSemanticColors.current
    var velocityPct by rememberSaveable { mutableFloatStateOf(80f) }
    var shipYears by rememberSaveable { mutableFloatStateOf(5f) }
    val result = remember(velocityPct, shipYears) {
        ScienceSpaceEngine.calculateTimeDilation(velocityPct.toDouble(), shipYears.toDouble())
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Speed, contentDescription = "Time dilation", tint = MaterialTheme.colorScheme.primary)
                Text("Einstein Time Dilation Calculator", style = MaterialTheme.typography.titleMedium)
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Spacecraft Velocity (% of c)", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format(Locale.US, "%.1f", velocityPct)}% c",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = velocityPct,
                    onValueChange = { velocityPct = it },
                    valueRange = 5f..99.5f,
                    modifier = Modifier.testTag("dilation_velocity_slider")
                )
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Shipboard Travel Duration", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${shipYears.toInt()} yrs",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Slider(
                    value = shipYears,
                    onValueChange = { shipYears = it },
                    valueRange = 1f..30f,
                    modifier = Modifier.testTag("dilation_years_slider")
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "EARTH TIME ELAPSED",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.2f", result.earthYearsElapsed)} Earth years",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Text(
                        text = "Lorentz Factor γ = ${String.format(Locale.US, "%.3f", result.lorentzFactor)} • You return ${String.format(Locale.US, "%.1f", result.yearsGained)} yrs younger than Earth!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun Carbon14Card() {
    val semantic = LocalSemanticColors.current
    var remainingPct by rememberSaveable { mutableFloatStateOf(50f) }
    val result = remember(remainingPct) {
        ScienceSpaceEngine.calculateCarbon14(remainingPct.toDouble())
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Science, contentDescription = "Carbon 14", tint = MaterialTheme.colorScheme.secondary)
                Text("Carbon-14 Radiometric Dating", style = MaterialTheme.typography.titleMedium)
            }

            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Remaining ¹⁴C Isotope Activity", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${String.format(Locale.US, "%.1f", remainingPct)}%",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Slider(
                    value = remainingPct,
                    onValueChange = { remainingPct = it },
                    valueRange = 0.5f..99f,
                    modifier = Modifier.testTag("c14_slider")
                )
            }

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "RADIOMETRIC AGE (t½ = 5,730 yrs)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "${AgeCalculatorEngine.formatNumber(result.estimatedYearsBp)} yrs BP",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Era: ${result.eraContext} • ${String.format(Locale.US, "%.2f", result.halfLivesElapsed)} half-lives elapsed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}
