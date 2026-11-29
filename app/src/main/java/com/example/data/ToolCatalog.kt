package com.example.data

import androidx.compose.runtime.Immutable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FireExtinguisher
import androidx.compose.material.icons.rounded.Hardware
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.ui.graphics.vector.ImageVector

enum class ToolCategory(val title: String, val subtitle: String) {
    PEOPLE("People & Milestones", "Chronological age, life stats & health"),
    PETS("Pets & Animals", "DNA dog curves, feline & exotic age"),
    APPLIANCES("Appliances & HVAC", "Water heater, furnace & AC serials"),
    SAFETY("Safety & Inspection", "DOT tires, batteries, NFPA & helmets"),
    SCIENCE("Science & Space", "Planets, moon phase, trees & physics"),
    VINTAGE("Vintage & Collectibles", "Zippo, guitars, amps, pianos & Singer")
}

@Immutable
data class RegistryTool(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: ToolCategory,
    val badge: String,
    val icon: ImageVector,
    val targetRoute: String
)

object ToolRoutes {
    const val TAB_AGE = "tab_age"
    const val TAB_TOOLS = "tab_tools"
    const val TAB_DECODERS = "tab_decoders"
    const val TAB_PETS_SPACE = "tab_pets_space"

    const val TOOL_AGE_DIFF = "tool_age_diff"
    const val TOOL_KOREAN_AGE = "tool_korean_age"
    const val TOOL_HEART_METABOLIC = "tool_heart_metabolic"
    const val TOOL_PREEMIE = "tool_preemie"
    const val TOOL_GRADE_LEVEL = "tool_grade_level"
    const val TOOL_DECODER_SAFETY = "tool_decoder_safety"
    const val TOOL_DECODER_APPLIANCE = "tool_decoder_appliance"
    const val TOOL_DECODER_VINTAGE = "tool_decoder_vintage"
    const val TOOL_PETS = "tool_pets"
    const val TOOL_SCIENCE = "tool_science"
}

object ToolCatalog {
    val allTools: List<RegistryTool> = listOf(
        // People & Milestones
        RegistryTool(
            id = "chronological_age",
            title = "Chronological Age & Life Stats",
            subtitle = "Live seconds, heartbeats, breaths, zodiac & next birthday",
            category = ToolCategory.PEOPLE,
            badge = "FLAGSHIP",
            icon = Icons.Rounded.Cake,
            targetRoute = ToolRoutes.TAB_AGE
        ),
        RegistryTool(
            id = "age_difference",
            title = "Age Difference Calculator",
            subtitle = "Exact calendar gap between any two birthdates",
            category = ToolCategory.PEOPLE,
            badge = "COMPARE",
            icon = Icons.AutoMirrored.Rounded.CompareArrows,
            targetRoute = ToolRoutes.TOOL_AGE_DIFF
        ),
        RegistryTool(
            id = "korean_age",
            title = "Korean Age Calculator",
            subtitle = "Legal international age vs. traditional Korean reckoning",
            category = ToolCategory.PEOPLE,
            badge = "CULTURAL",
            icon = Icons.Rounded.Translate,
            targetRoute = ToolRoutes.TOOL_KOREAN_AGE
        ),
        RegistryTool(
            id = "heart_metabolic",
            title = "Heart & Metabolic Age",
            subtitle = "Cardiovascular & biological age estimate from vitals",
            category = ToolCategory.PEOPLE,
            badge = "BIOMETRIC",
            icon = Icons.Rounded.Favorite,
            targetRoute = ToolRoutes.TOOL_HEART_METABOLIC
        ),
        RegistryTool(
            id = "preemie_adjusted",
            title = "Preemie Adjusted Age",
            subtitle = "Corrected developmental age from gestational weeks",
            category = ToolCategory.PEOPLE,
            badge = "PEDIATRIC",
            icon = Icons.Rounded.ChildCare,
            targetRoute = ToolRoutes.TOOL_PREEMIE
        ),
        RegistryTool(
            id = "grade_level",
            title = "Grade Level by Age",
            subtitle = "K–12 school grade & graduation year from Sept 1 cutoff",
            category = ToolCategory.PEOPLE,
            badge = "ACADEMIC",
            icon = Icons.Rounded.School,
            targetRoute = ToolRoutes.TOOL_GRADE_LEVEL
        ),

        // Pets & Animals
        RegistryTool(
            id = "dog_age_dna",
            title = "Dog Age (DNA & Size Curve)",
            subtitle = "UCSD epigenetic formula & small-to-giant breed curve",
            category = ToolCategory.PETS,
            badge = "DNA + AVMA",
            icon = Icons.Rounded.Pets,
            targetRoute = ToolRoutes.TOOL_PETS
        ),
        RegistryTool(
            id = "cat_age_aafp",
            title = "Cat Age (AAFP Curve)",
            subtitle = "Feline life stages from kitten to super senior",
            category = ToolCategory.PETS,
            badge = "AAFP",
            icon = Icons.Rounded.Pets,
            targetRoute = ToolRoutes.TOOL_PETS
        ),
        RegistryTool(
            id = "exotic_pets",
            title = "Birds, Rabbits, Fish & Horses",
            subtitle = "Multi-species human-equivalent & reverse age converter",
            category = ToolCategory.PETS,
            badge = "9 SPECIES",
            icon = Icons.Rounded.AutoAwesome,
            targetRoute = ToolRoutes.TOOL_PETS
        ),

        // Appliances & HVAC
        RegistryTool(
            id = "water_heater_decoder",
            title = "Water Heater Serial Decoder",
            subtitle = "Rheem, Ruud, Bradford White & A.O. Smith manufacture age",
            category = ToolCategory.APPLIANCES,
            badge = "3 BRANDS",
            icon = Icons.Rounded.HomeRepairService,
            targetRoute = ToolRoutes.TOOL_DECODER_APPLIANCE
        ),
        RegistryTool(
            id = "hvac_serial_decoder",
            title = "HVAC & Furnace Serial Lookup",
            subtitle = "Carrier, Bryant, Goodman, Amana, Lennox & Trane codes",
            category = ToolCategory.APPLIANCES,
            badge = "HVAC",
            icon = Icons.Rounded.Build,
            targetRoute = ToolRoutes.TOOL_DECODER_APPLIANCE
        ),
        RegistryTool(
            id = "whirlpool_maytag_decoder",
            title = "Whirlpool / Maytag Decoder",
            subtitle = "Kitchen & laundry serial plate manufacture week & year",
            category = ToolCategory.APPLIANCES,
            badge = "APPLIANCE",
            icon = Icons.Rounded.Hardware,
            targetRoute = ToolRoutes.TOOL_DECODER_APPLIANCE
        ),

        // Safety & Inspection
        RegistryTool(
            id = "tire_dot_decoder",
            title = "Tire DOT Date Code Decoder",
            subtitle = "4-digit WWYY lookup with 6-yr & 10-yr NHTSA safety alerts",
            category = ToolCategory.SAFETY,
            badge = "DOT / NHTSA",
            icon = Icons.Rounded.DirectionsCar,
            targetRoute = ToolRoutes.TOOL_DECODER_SAFETY
        ),
        RegistryTool(
            id = "car_battery_decoder",
            title = "Car Battery Date Code",
            subtitle = "Decode BCI month-letter + year stamp & 3–5 yr health",
            category = ToolCategory.SAFETY,
            badge = "BCI CODE",
            icon = Icons.Rounded.BatteryChargingFull,
            targetRoute = ToolRoutes.TOOL_DECODER_SAFETY
        ),
        RegistryTool(
            id = "smoke_detector_nfpa",
            title = "Smoke Detector (NFPA 72)",
            subtitle = "10-year sensor expiration checker for home safety",
            category = ToolCategory.SAFETY,
            badge = "NFPA 72",
            icon = Icons.Rounded.Sensors,
            targetRoute = ToolRoutes.TOOL_DECODER_SAFETY
        ),
        RegistryTool(
            id = "propane_tank_exp",
            title = "Propane Tank & Extinguisher",
            subtitle = "12-year DOT cylinder, car seat & helmet expiration checks",
            category = ToolCategory.SAFETY,
            badge = "DOT / UL",
            icon = Icons.Rounded.FireExtinguisher,
            targetRoute = ToolRoutes.TOOL_DECODER_SAFETY
        ),

        // Science & Space
        RegistryTool(
            id = "planet_age",
            title = "Age on Other Planets",
            subtitle = "Orbital years & next birthday from Mercury to Pluto",
            category = ToolCategory.SCIENCE,
            badge = "9 WORLDS",
            icon = Icons.Rounded.Public,
            targetRoute = ToolRoutes.TOOL_SCIENCE
        ),
        RegistryTool(
            id = "moon_phase",
            title = "Moon Age & Phase Tool",
            subtitle = "Synodic lunar age, illumination % & visual lunar render",
            category = ToolCategory.SCIENCE,
            badge = "LUNAR",
            icon = Icons.Rounded.NightsStay,
            targetRoute = ToolRoutes.TOOL_SCIENCE
        ),
        RegistryTool(
            id = "tree_age_dbh",
            title = "Tree Age Calculator (DBH)",
            subtitle = "Trunk circumference or diameter × species growth factor",
            category = ToolCategory.SCIENCE,
            badge = "BOTANY",
            icon = Icons.Rounded.Eco,
            targetRoute = ToolRoutes.TOOL_SCIENCE
        ),
        RegistryTool(
            id = "time_dilation",
            title = "Einstein Time Dilation",
            subtitle = "Relativistic Lorentz factor γ at fractions of light speed",
            category = ToolCategory.SCIENCE,
            badge = "PHYSICS",
            icon = Icons.Rounded.Speed,
            targetRoute = ToolRoutes.TOOL_SCIENCE
        ),
        RegistryTool(
            id = "carbon_14",
            title = "Carbon-14 Radiometric Dating",
            subtitle = "Calculate artifact age from remaining ¹⁴C isotope %",
            category = ToolCategory.SCIENCE,
            badge = "ISOTOPE",
            icon = Icons.Rounded.Science,
            targetRoute = ToolRoutes.TOOL_SCIENCE
        ),

        // Vintage & Collectibles
        RegistryTool(
            id = "zippo_decoder",
            title = "Zippo Lighter Date Code",
            subtitle = "Decode Bradford PA month letters & Roman/numeric stamps",
            category = ToolCategory.VINTAGE,
            badge = "1986–2026",
            icon = Icons.Rounded.LocalFireDepartment,
            targetRoute = ToolRoutes.TOOL_DECODER_VINTAGE
        ),
        RegistryTool(
            id = "guitar_amp_lookup",
            title = "Gibson, Martin & Fender Lookup",
            subtitle = "Decode vintage USA guitar serials & Fender QA amp codes",
            category = ToolCategory.VINTAGE,
            badge = "INSTRUMENTS",
            icon = Icons.Rounded.MusicNote,
            targetRoute = ToolRoutes.TOOL_DECODER_VINTAGE
        ),
        RegistryTool(
            id = "piano_singer_lookup",
            title = "Yamaha Piano & Singer Lookup",
            subtitle = "Hamamatsu piano milestones & vintage Singer prefixes",
            category = ToolCategory.VINTAGE,
            badge = "ANTIQUE",
            icon = Icons.Rounded.HistoryEdu,
            targetRoute = ToolRoutes.TOOL_DECODER_VINTAGE
        )
    )
}
