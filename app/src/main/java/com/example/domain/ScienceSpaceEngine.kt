package com.example.domain

import androidx.compose.runtime.Immutable
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

@Immutable
data class PlanetAgeInfo(
    val name: String,
    val orbitalPeriodEarthDays: Double,
    val ageInPlanetYears: Double,
    val daysUntilNextBirthday: Int,
    val tagline: String
)

@Immutable
data class MoonPhaseInfo(
    val lunarAgeDays: Double,
    val illuminationPercent: Int,
    val phaseFraction: Float, // 0..1 (0=New, 0.5=Full)
    val phaseName: String,
    val daysToFullMoon: Double,
    val daysToNewMoon: Double
)

enum class TreeSpecies(val commonName: String, val growthFactor: Double) {
    RED_OAK("Red Oak", 4.0),
    WHITE_OAK("White Oak", 5.0),
    SUGAR_MAPLE("Sugar Maple", 5.0),
    SILVER_MAPLE("Silver Maple", 3.0),
    RED_MAPLE("Red Maple", 4.5),
    BLACK_WALNUT("Black Walnut", 4.5),
    WHITE_PINE("Eastern White Pine", 3.5),
    DOUGLAS_FIR("Douglas Fir", 4.5),
    AMERICAN_ELM("American Elm", 4.0),
    SHAGBARK_HICKORY("Shagbark Hickory", 7.5),
    COTTONWOOD("Cottonwood", 2.0),
    GREEN_ASH("Green Ash", 4.0)
}

@Immutable
data class TreeAgeResult(
    val diameterInches: Double,
    val estimatedYears: Int,
    val estimatedPlantYear: Int,
    val formulaBreakdown: String
)

@Immutable
data class TimeDilationResult(
    val velocityPercentC: Double,
    val speedKmPerSec: Double,
    val lorentzFactor: Double,
    val travelerYears: Double,
    val earthYearsElapsed: Double,
    val yearsGained: Double
)

@Immutable
data class Carbon14Result(
    val remainingPercent: Double,
    val estimatedYearsBp: Long,
    val halfLivesElapsed: Double,
    val eraContext: String
)

object ScienceSpaceEngine {

    private const val SYNODIC_MONTH = 29.53058867
    private const val C_KM_PER_SEC = 299_792.458
    private const val C14_HALF_LIFE = 5730.0

    private val PLANET_DEFS = listOf(
        Triple("Mercury", 87.969, "Fastest inner orbit"),
        Triple("Venus", 224.701, "Day longer than year"),
        Triple("Earth", 365.256, "Home reference orbit"),
        Triple("Mars", 686.980, "Red Planet calendar"),
        Triple("Jupiter", 4332.59, "Gas giant orbital year"),
        Triple("Saturn", 10759.22, "Ringed outer orbit"),
        Triple("Uranus", 30688.50, "Tilted ice giant"),
        Triple("Neptune", 60195.00, "Deep blue outer edge"),
        Triple("Pluto", 90560.00, "Kuiper belt dwarf")
    )

    fun calculatePlanetaryAges(earthDaysOld: Long): List<PlanetAgeInfo> {
        val days = max(0L, earthDaysOld).toDouble()
        return PLANET_DEFS.map { (name, period, tag) ->
            val pAge = days / period
            val nextWhole = kotlin.math.floor(pAge) + 1.0
            val daysToNext = ((nextWhole * period) - days).toInt().coerceAtLeast(0)
            PlanetAgeInfo(
                name = name,
                orbitalPeriodEarthDays = period,
                ageInPlanetYears = pAge,
                daysUntilNextBirthday = daysToNext,
                tagline = tag
            )
        }
    }

    fun calculateMoonPhase(date: SimpleDate): MoonPhaseInfo {
        // Known New Moon epoch: Jan 6, 2000 18:14 UTC (approx 2000-01-06.76)
        val epoch = SimpleDate(2000, 1, 6)
        val diffDays = AgeCalculatorEngine.daysBetween(epoch, date).toDouble() + 0.5 - 0.76
        val rawCycle = ((diffDays % SYNODIC_MONTH) + SYNODIC_MONTH) % SYNODIC_MONTH
        val fraction = (rawCycle / SYNODIC_MONTH).toFloat()
        val illumination = ((1.0 - cos(2.0 * PI * fraction)) / 2.0 * 100.0).toInt().coerceIn(0, 100)

        val phaseName = when {
            rawCycle < 1.84566 -> "New Moon"
            rawCycle < 5.53699 -> "Waxing Crescent"
            rawCycle < 9.22831 -> "First Quarter"
            rawCycle < 12.91963 -> "Waxing Gibbous"
            rawCycle < 16.61096 -> "Full Moon"
            rawCycle < 20.30228 -> "Waning Gibbous"
            rawCycle < 23.99361 -> "Last Quarter"
            rawCycle < 27.68493 -> "Waning Crescent"
            else -> "New Moon"
        }

        val fullTarget = SYNODIC_MONTH / 2.0
        val daysToFull = if (rawCycle <= fullTarget) fullTarget - rawCycle else (SYNODIC_MONTH - rawCycle) + fullTarget
        val daysToNew = SYNODIC_MONTH - rawCycle

        return MoonPhaseInfo(
            lunarAgeDays = rawCycle,
            illuminationPercent = illumination,
            phaseFraction = fraction,
            phaseName = phaseName,
            daysToFullMoon = daysToFull,
            daysToNewMoon = daysToNew
        )
    }

    fun calculateTreeAge(
        measurementValue: Double,
        isCircumference: Boolean,
        isCentimeters: Boolean,
        species: TreeSpecies
    ): TreeAgeResult {
        val inInches = if (isCentimeters) measurementValue / 2.54 else measurementValue
        val dbhInches = if (isCircumference) inInches / PI else inInches
        val years = kotlin.math.round(dbhInches * species.growthFactor).toInt().coerceAtLeast(1)
        val currentYear = SimpleDate.today().year
        return TreeAgeResult(
            diameterInches = dbhInches,
            estimatedYears = years,
            estimatedPlantYear = currentYear - years,
            formulaBreakdown = "DBH (${String.format(java.util.Locale.US, "%.1f", dbhInches)}\") × ${species.growthFactor} (${species.commonName} growth factor)"
        )
    }

    fun calculateTimeDilation(velocityPercentC: Double, travelerYears: Double): TimeDilationResult {
        val beta = (velocityPercentC / 100.0).coerceIn(0.0, 0.9999)
        val gamma = 1.0 / sqrt(1.0 - beta * beta)
        val earthYears = travelerYears * gamma
        return TimeDilationResult(
            velocityPercentC = beta * 100.0,
            speedKmPerSec = beta * C_KM_PER_SEC,
            lorentzFactor = gamma,
            travelerYears = travelerYears,
            earthYearsElapsed = earthYears,
            yearsGained = (earthYears - travelerYears).coerceAtLeast(0.0)
        )
    }

    fun calculateCarbon14(remainingPercent: Double): Carbon14Result {
        val p = remainingPercent.coerceIn(0.1, 99.9)
        val fraction = p / 100.0
        val halfLives = -ln(fraction) / ln(2.0)
        val ageYears = (halfLives * C14_HALF_LIFE).toLong()
        val era = when {
            ageYears < 500 -> "Early Modern / Colonial Period"
            ageYears < 1500 -> "Medieval / Post-Classical Era"
            ageYears < 3000 -> "Iron Age / Classical Antiquity"
            ageYears < 5500 -> "Bronze Age / Early Civilizations"
            ageYears < 11500 -> "Neolithic / Agricultural Revolution"
            ageYears < 40000 -> "Upper Paleolithic / Ice Age"
            else -> "Near C-14 Detection Limit (~50,000 yrs)"
        }
        return Carbon14Result(
            remainingPercent = p,
            estimatedYearsBp = ageYears,
            halfLivesElapsed = halfLives,
            eraContext = era
        )
    }
}
