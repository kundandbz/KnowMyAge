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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.domain.ApplianceBrand
import com.example.domain.SafetyItemType
import com.example.domain.SerialDecoderEngine
import com.example.domain.SimpleDate
import com.example.domain.VintageItemType
import com.example.ui.components.DatePickerFieldCard
import com.example.ui.components.DecoderResultCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun DecodersHubScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    selectedSafetyItem: SafetyItemType,
    onSelectSafetyItem: (SafetyItemType) -> Unit,
    selectedApplianceBrand: ApplianceBrand,
    onSelectApplianceBrand: (ApplianceBrand) -> Unit,
    selectedVintageItem: VintageItemType,
    onSelectVintageItem: (VintageItemType) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf("Safety & DOT", "Appliances", "Vintage")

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
            item(key = "decoder_header") {
                SectionHeader(
                    title = "Serial & Expiration Decoders",
                    subtitle = "Decode manufacturing timestamps & safety compliance windows",
                    badge = "REGISTRY"
                )
            }

            item(key = "decoder_tabs") {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("decoder_segmented_tabs")
                ) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                            onClick = { onSelectTab(index) },
                            selected = selectedTab == index,
                            modifier = Modifier.testTag("decoder_tab_$index")
                        ) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }

            item(key = "decoder_content") {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(160)) togetherWith fadeOut(animationSpec = tween(120))
                    },
                    label = "decoder_tab_content"
                ) { tab ->
                    when (tab) {
                        0 -> SafetyInspectionSuite(
                            selectedSafetyItem = selectedSafetyItem,
                            onSelectSafetyItem = onSelectSafetyItem
                        )
                        1 -> ApplianceSerialDecoderSuite(
                            selectedBrand = selectedApplianceBrand,
                            onSelectBrand = onSelectApplianceBrand
                        )
                        else -> VintageCollectiblesSuite(
                            selectedVintage = selectedVintageItem,
                            onSelectVintage = onSelectVintageItem
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyInspectionSuite(
    selectedSafetyItem: SafetyItemType,
    onSelectSafetyItem: (SafetyItemType) -> Unit
) {
    val semantic = LocalSemanticColors.current

    // 1. Tire DOT Code
    var tireDotInput by rememberSaveable { mutableStateOf("2421") }
    val tireResult = remember(tireDotInput) { SerialDecoderEngine.decodeTireDot(tireDotInput) }

    // 2. Car Battery BCI Code
    var batteryInput by rememberSaveable { mutableStateOf("D23") }
    val batteryResult = remember(batteryInput) { SerialDecoderEngine.decodeCarBattery(batteryInput) }

    // 3. Household Safety Gear Expiration
    var mfgDate by remember { mutableStateOf(SimpleDate(2019, 4, 15)) }
    var carSeatLifespan by rememberSaveable { mutableIntStateOf(7) }
    val effectiveYears = if (selectedSafetyItem == SafetyItemType.CAR_SEAT) carSeatLifespan else selectedSafetyItem.defaultYears
    val safetyResult = remember(selectedSafetyItem, mfgDate, effectiveYears) {
        SerialDecoderEngine.evaluateSafetyItem(selectedSafetyItem, mfgDate, effectiveYears)
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Tire DOT Section
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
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
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = "Tire DOT decoder",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tire DOT Date Code Decoder",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                OutlinedTextField(
                    value = tireDotInput,
                    onValueChange = { if (it.length <= 12) tireDotInput = it },
                    label = { Text("Last 4 Digits of Sidewall DOT Code (WWYY)") },
                    placeholder = { Text("e.g., 2421 or DOT U2LL LMLR 2421") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tire_dot_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("4224" to "Recent", "2419" to "Aging", "0815" to "Expired").forEach { (code, tag) ->
                        AssistChip(
                            onClick = { tireDotInput = code },
                            label = { Text("$code ($tag)") },
                            modifier = Modifier.testTag("tire_sample_$code")
                        )
                    }
                }
                DecoderResultCard(result = tireResult)
            }
        }

        // Car Battery Section
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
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
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Car battery decoder",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Car Battery Date Code Decoder",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                OutlinedTextField(
                    value = batteryInput,
                    onValueChange = { if (it.length <= 8) batteryInput = it },
                    label = { Text("Battery Shipping Sticker (Letter + Year)") },
                    placeholder = { Text("e.g., D23, B25, K20") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("battery_code_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("C25", "D23", "K20").forEach { sample ->
                        AssistChip(
                            onClick = { batteryInput = sample },
                            label = { Text("Try $sample") },
                            modifier = Modifier.testTag("battery_sample_$sample")
                        )
                    }
                }
                DecoderResultCard(result = batteryResult)
            }
        }

        // NFPA / DOT / Helmet Safety Item Expiration Checker
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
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
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "Safety expiration checker",
                        tint = semantic.caution
                    )
                    Text(
                        text = "Home & Gear Safety Expiration",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SafetyItemType.entries, key = { it.name }) { item ->
                        FilterChip(
                            selected = selectedSafetyItem == item,
                            onClick = { onSelectSafetyItem(item) },
                            label = { Text(item.displayName) },
                            modifier = Modifier.testTag("safety_chip_${item.name.lowercase()}")
                        )
                    }
                }
                DatePickerFieldCard(
                    label = "Manufacture / Stamp Date",
                    date = mfgDate,
                    subtitle = selectedSafetyItem.ruleBadge,
                    onDateSelected = { mfgDate = it },
                    testTagName = "safety_mfg_date_picker"
                )
                if (selectedSafetyItem == SafetyItemType.CAR_SEAT) {
                    Column {
                        Text(
                            text = "Manufacturer Expiration Limit: $carSeatLifespan years",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = carSeatLifespan.toFloat(),
                            onValueChange = { carSeatLifespan = it.toInt() },
                            valueRange = 6f..10f,
                            steps = 3,
                            modifier = Modifier.testTag("car_seat_years_slider")
                        )
                    }
                }
                DecoderResultCard(result = safetyResult)
            }
        }
    }
}

@Composable
private fun ApplianceSerialDecoderSuite(
    selectedBrand: ApplianceBrand,
    onSelectBrand: (ApplianceBrand) -> Unit
) {
    val semantic = LocalSemanticColors.current
    var serialInput by rememberSaveable(selectedBrand.name) { mutableStateOf(selectedBrand.sampleSerial) }
    val result = remember(selectedBrand, serialInput) {
        SerialDecoderEngine.decodeApplianceSerial(selectedBrand, serialInput)
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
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
                    imageVector = Icons.Rounded.Build,
                    contentDescription = "Appliance serial decoder",
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Column {
                    Text(
                        text = "Water Heater, HVAC & Appliance Decoder",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Select manufacturer from rating plate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ApplianceBrand.entries, key = { it.name }) { brand ->
                    FilterChip(
                        selected = selectedBrand == brand,
                        onClick = {
                            onSelectBrand(brand)
                            serialInput = brand.sampleSerial
                        },
                        label = { Text(brand.displayName) },
                        modifier = Modifier.testTag("appliance_brand_${brand.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = serialInput,
                onValueChange = { if (it.length <= 20) serialInput = it },
                label = { Text("${selectedBrand.displayName} Serial Number") },
                supportingText = { Text("Format: ${selectedBrand.formatHint}") },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("appliance_serial_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { serialInput = selectedBrand.sampleSerial },
                    label = { Text("Load Sample (${selectedBrand.sampleSerial})") },
                    modifier = Modifier.testTag("appliance_sample_chip")
                )
            }

            DecoderResultCard(result = result)
        }
    }
}

@Composable
private fun VintageCollectiblesSuite(
    selectedVintage: VintageItemType,
    onSelectVintage: (VintageItemType) -> Unit
) {
    val semantic = LocalSemanticColors.current
    var codeInput by rememberSaveable(selectedVintage.name) { mutableStateOf(selectedVintage.sampleCode) }
    val result = remember(selectedVintage, codeInput) {
        SerialDecoderEngine.decodeVintageSerial(selectedVintage, codeInput)
    }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = if (semantic.isDark) 0.dp else 1.5.dp,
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
                    imageVector = Icons.Rounded.HistoryEdu,
                    contentDescription = "Vintage decoder",
                    tint = semantic.safe
                )
                Column {
                    Text(
                        text = "Vintage & Collectibles Age Lookup",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Guitars, lighters, amps, pianos & sewing machines",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(VintageItemType.entries, key = { it.name }) { item ->
                    FilterChip(
                        selected = selectedVintage == item,
                        onClick = {
                            onSelectVintage(item)
                            codeInput = item.sampleCode
                        },
                        label = { Text(item.displayName) },
                        modifier = Modifier.testTag("vintage_type_${item.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = codeInput,
                onValueChange = { if (it.length <= 20) codeInput = it },
                label = { Text("${selectedVintage.displayName} Stamp / Serial") },
                supportingText = { Text(selectedVintage.hint) },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vintage_code_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(
                    onClick = { codeInput = selectedVintage.sampleCode },
                    label = { Text("Sample: ${selectedVintage.sampleCode}") },
                    modifier = Modifier.testTag("vintage_sample_chip")
                )
                if (selectedVintage == VintageItemType.ZIPPO) {
                    AssistChip(
                        onClick = { codeInput = "C XV" },
                        label = { Text("Vintage: C XV") }
                    )
                }
            }

            DecoderResultCard(result = result)
        }
    }
}
