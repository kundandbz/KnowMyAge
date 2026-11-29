package com.example.domain

import androidx.compose.runtime.Immutable
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
data class SimpleDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
) : Comparable<SimpleDate> {
    override fun compareTo(other: SimpleDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    fun toCalendar(hour: Int = 0, minute: Int = 0, second: Int = 0): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun toUtcMidnightMillis(): Long {
        return Calendar.getInstance(UTC_TZ).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }.timeInMillis
    }

    fun formatMedium(): String {
        val cal = toCalendar(12, 0, 0)
        return MEDIUM_DATE_FMT.get()!!.format(cal.time)
    }

    fun formatFullWithWeekday(): String {
        val cal = toCalendar(12, 0, 0)
        return FULL_DATE_FMT.get()!!.format(cal.time)
    }

    fun dayOfWeekName(): String {
        val cal = toCalendar(12, 0, 0)
        return WEEKDAY_FMT.get()!!.format(cal.time)
    }

    companion object {
        private val UTC_TZ: TimeZone = TimeZone.getTimeZone("UTC")
        private val MEDIUM_DATE_FMT = ThreadLocal.withInitial { SimpleDateFormat("MMM d, yyyy", Locale.US) }
        private val FULL_DATE_FMT = ThreadLocal.withInitial { SimpleDateFormat("EEEE, MMM d, yyyy", Locale.US) }
        private val WEEKDAY_FMT = ThreadLocal.withInitial { SimpleDateFormat("EEEE", Locale.US) }

        fun today(): SimpleDate {
            val cal = Calendar.getInstance()
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }

        fun fromUtcMillis(millis: Long): SimpleDate {
            val cal = Calendar.getInstance(UTC_TZ).apply {
                timeInMillis = millis
            }
            return SimpleDate(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH)
            )
        }
    }
}

@Immutable
data class ChronologicalAgeResult(
    val isValid: Boolean,
    val years: Int,
    val months: Int,
    val days: Int,
    val liveHours: Int,
    val liveMinutes: Int,
    val liveSeconds: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val totalSeconds: Long,
    val nextBirthdayDate: SimpleDate,
    val daysUntilNextBirthday: Int,
    val nextBirthdayWeekday: String,
    val yearProgressFraction: Float,
    val halfBirthdayDate: SimpleDate,
    val daysUntilHalfBirthday: Int,
    val bornWeekday: String,
    val leapYearsLived: Int,
    val heartbeatsEstimate: Long,
    val breathsEstimate: Long,
    val yearsSleptEstimate: Double,
    val blinksEstimate: Long,
    val earthOrbitKm: Long,
    val fullMoonsWitnessed: Int,
    val westernZodiac: ZodiacInfo,
    val chineseZodiac: ChineseZodiacInfo,
    val birthstone: String,
    val generation: GenerationInfo,
    val koreanLegalAge: Int,
    val koreanTraditionalAge: Int
)

@Immutable
data class ZodiacInfo(val sign: String, val element: String, val dateRange: String)
@Immutable
data class ChineseZodiacInfo(val animal: String, val element: String)
@Immutable
data class GenerationInfo(val name: String, val span: String)

@Immutable
data class AgeDifferenceResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val totalWeeks: Long,
    val totalMonths: Long,
    val totalHours: Long,
    val olderLabel: String
)

@Immutable
data class PreemieAdjustedAgeResult(
    val chronologicalWeeks: Double,
    val correctedWeeks: Double,
    val chronologicalMonths: Int,
    val chronologicalDaysRem: Int,
    val correctedMonths: Int,
    val correctedDaysRem: Int,
    val weeksPremature: Int,
    val guidanceNote: String
)

@Immutable
data class HeartMetabolicResult(
    val chronologicalAge: Int,
    val heartAge: Int,
    val metabolicAge: Int,
    val deltaYears: Int,
    val ratingLabel: String,
    val summary: String
)

@Immutable
data class GradeLevelResult(
    val chronologicalAge: Int,
    val estimatedGrade: String,
    val schoolStage: String,
    val expectedGraduationYear: Int,
    val note: String
)

object AgeCalculatorEngine {

    private const val MS_PER_DAY = 86_400_000L
    private val INTEGER_FORMATTER = ThreadLocal.withInitial { NumberFormat.getIntegerInstance(Locale.US) }

    fun formatNumber(value: Long): String = INTEGER_FORMATTER.get()!!.format(value)

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }
    }

    fun daysBetween(start: SimpleDate, end: SimpleDate): Long {
        val diffMs = end.toUtcMidnightMillis() - start.toUtcMidnightMillis()
        return diffMs / MS_PER_DAY
    }

    fun calculatePeriod(start: SimpleDate, end: SimpleDate): Triple<Int, Int, Int> {
        if (end < start) return Triple(0, 0, 0)
        var years = end.year - start.year
        var months = end.month - start.month
        var days = end.day - start.day

        if (days < 0) {
            months -= 1
            val prevMonthYear = if (end.month == 1) end.year - 1 else end.year
            val prevMonth = if (end.month == 1) 12 else end.month - 1
            days += daysInMonth(prevMonthYear, prevMonth)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        return Triple(years, months, days)
    }

    fun calculateChronologicalAge(
        birthDate: SimpleDate,
        targetDate: SimpleDate,
        nowMillis: Long,
        useLiveClock: Boolean
    ): ChronologicalAgeResult {
        if (targetDate < birthDate) {
            val defaultZodiac = westernZodiac(birthDate.month, birthDate.day)
            val defaultChinese = chineseZodiac(birthDate.year)
            return ChronologicalAgeResult(
                isValid = false,
                years = 0, months = 0, days = 0,
                liveHours = 0, liveMinutes = 0, liveSeconds = 0,
                totalMonths = 0, totalWeeks = 0, totalDays = 0,
                totalHours = 0, totalMinutes = 0, totalSeconds = 0,
                nextBirthdayDate = birthDate,
                daysUntilNextBirthday = 0,
                nextBirthdayWeekday = birthDate.dayOfWeekName(),
                yearProgressFraction = 0f,
                halfBirthdayDate = birthDate,
                daysUntilHalfBirthday = 0,
                bornWeekday = birthDate.dayOfWeekName(),
                leapYearsLived = 0,
                heartbeatsEstimate = 0,
                breathsEstimate = 0,
                yearsSleptEstimate = 0.0,
                blinksEstimate = 0,
                earthOrbitKm = 0,
                fullMoonsWitnessed = 0,
                westernZodiac = defaultZodiac,
                chineseZodiac = defaultChinese,
                birthstone = birthstoneForMonth(birthDate.month),
                generation = generationForYear(birthDate.year),
                koreanLegalAge = 0,
                koreanTraditionalAge = 1
            )
        }

        val (years, months, days) = calculatePeriod(birthDate, targetDate)
        val totalDays = daysBetween(birthDate, targetDate)
        val totalMonths = years.toLong() * 12L + months.toLong()
        val totalWeeks = totalDays / 7L

        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val liveH = if (useLiveClock) nowCal.get(Calendar.HOUR_OF_DAY) else 0
        val liveM = if (useLiveClock) nowCal.get(Calendar.MINUTE) else 0
        val liveS = if (useLiveClock) nowCal.get(Calendar.SECOND) else 0

        val totalHours = totalDays * 24L + liveH
        val totalMinutes = totalHours * 60L + liveM
        val totalSeconds = totalMinutes * 60L + liveS

        // Next birthday calculation
        val nextBdayYear = if (
            targetDate.month < birthDate.month ||
            (targetDate.month == birthDate.month && targetDate.day < birthDate.day)
        ) {
            targetDate.year
        } else {
            targetDate.year + 1
        }
        val clampedNextDay = minOf(birthDate.day, daysInMonth(nextBdayYear, birthDate.month))
        val nextBirthday = SimpleDate(nextBdayYear, birthDate.month, clampedNextDay)
        val daysUntilNextBirthday = if (targetDate.month == birthDate.month && targetDate.day == birthDate.day) {
            0
        } else {
            daysBetween(targetDate, nextBirthday).toInt()
        }

        val prevBdayYear = nextBdayYear - 1
        val clampedPrevDay = minOf(birthDate.day, daysInMonth(prevBdayYear, birthDate.month))
        val prevBirthday = SimpleDate(prevBdayYear, birthDate.month, clampedPrevDay)
        val cycleDays = max(1L, daysBetween(prevBirthday, nextBirthday))
        val elapsedInYear = if (daysUntilNextBirthday == 0) cycleDays else daysBetween(prevBirthday, targetDate)
        val yearProgress = (elapsedInYear.toFloat() / cycleDays.toFloat()).coerceIn(0f, 1f)

        // Half-birthday calculation (+6 months from birth month)
        val halfMonth = ((birthDate.month - 1 + 6) % 12) + 1
        var halfYear = targetDate.year
        var halfDay = minOf(birthDate.day, daysInMonth(halfYear, halfMonth))
        var halfDate = SimpleDate(halfYear, halfMonth, halfDay)
        if (halfDate < targetDate) {
            halfYear += 1
            halfDay = minOf(birthDate.day, daysInMonth(halfYear, halfMonth))
            halfDate = SimpleDate(halfYear, halfMonth, halfDay)
        }
        val daysUntilHalf = daysBetween(targetDate, halfDate).toInt()

        // Count leap days (Feb 29) experienced between birthDate and targetDate
        var leapCount = 0
        for (y in birthDate.year..targetDate.year) {
            if (isLeapYear(y)) {
                val feb29 = SimpleDate(y, 2, 29)
                if (feb29 >= birthDate && feb29 <= targetDate) {
                    leapCount++
                }
            }
        }

        // Human biological & astronomical estimates
        val heartbeats = totalMinutes * 72L
        val breaths = totalMinutes * 16L
        val yearsSlept = (totalDays / 365.2425) / 3.0
        val blinks = totalMinutes * 15L * 2L / 3L // ~15/min while awake (~16h/day)
        val earthOrbitKm = ((totalDays / 365.256) * 940_000_000.0).toLong()
        val fullMoons = (totalDays / 29.530588).toInt()

        val koreanTraditional = max(1, targetDate.year - birthDate.year + 1)

        return ChronologicalAgeResult(
            isValid = true,
            years = years,
            months = months,
            days = days,
            liveHours = liveH,
            liveMinutes = liveM,
            liveSeconds = liveS,
            totalMonths = totalMonths,
            totalWeeks = totalWeeks,
            totalDays = totalDays,
            totalHours = totalHours,
            totalMinutes = totalMinutes,
            totalSeconds = totalSeconds,
            nextBirthdayDate = nextBirthday,
            daysUntilNextBirthday = daysUntilNextBirthday,
            nextBirthdayWeekday = nextBirthday.dayOfWeekName(),
            yearProgressFraction = yearProgress,
            halfBirthdayDate = halfDate,
            daysUntilHalfBirthday = daysUntilHalf,
            bornWeekday = birthDate.dayOfWeekName(),
            leapYearsLived = leapCount,
            heartbeatsEstimate = heartbeats,
            breathsEstimate = breaths,
            yearsSleptEstimate = yearsSlept,
            blinksEstimate = blinks,
            earthOrbitKm = earthOrbitKm,
            fullMoonsWitnessed = fullMoons,
            westernZodiac = westernZodiac(birthDate.month, birthDate.day),
            chineseZodiac = chineseZodiac(birthDate.year),
            birthstone = birthstoneForMonth(birthDate.month),
            generation = generationForYear(birthDate.year),
            koreanLegalAge = years,
            koreanTraditionalAge = koreanTraditional
        )
    }

    fun calculateAgeDifference(first: SimpleDate, second: SimpleDate): AgeDifferenceResult {
        val earlier = if (first <= second) first else second
        val later = if (first <= second) second else first
        val (y, m, d) = calculatePeriod(earlier, later)
        val totalDays = daysBetween(earlier, later)
        val label = when {
            first < second -> "Person 1 is older"
            second < first -> "Person 2 is older"
            else -> "Born on the exact same day!"
        }
        return AgeDifferenceResult(
            years = y,
            months = m,
            days = d,
            totalDays = totalDays,
            totalWeeks = totalDays / 7L,
            totalMonths = y.toLong() * 12L + m.toLong(),
            totalHours = totalDays * 24L,
            olderLabel = label
        )
    }

    fun calculatePreemieAdjustedAge(
        birthDate: SimpleDate,
        gestationalWeeksAtBirth: Int,
        today: SimpleDate = SimpleDate.today()
    ): PreemieAdjustedAgeResult {
        val isFuture = birthDate > today
        val totalDays = max(0L, daysBetween(birthDate, today))
        val weeksPremature = (40 - gestationalWeeksAtBirth).coerceIn(0, 18)
        val prematureDays = weeksPremature * 7L
        val correctedTotalDays = max(0L, totalDays - prematureDays)

        val chronoWeeks = totalDays / 7.0
        val correctedWeeks = correctedTotalDays / 7.0

        val chronoMonths = (totalDays / 30.4375).toInt()
        val chronoRemDays = (totalDays - (chronoMonths * 30.4375).roundToInt()).toInt().coerceAtLeast(0)

        val corrMonths = (correctedTotalDays / 30.4375).toInt()
        val corrRemDays = (correctedTotalDays - (corrMonths * 30.4375).roundToInt()).toInt().coerceAtLeast(0)

        val note = when {
            isFuture -> "Selected birth date is in the future. Pick a past birth date to compute chronological and adjusted age."
            weeksPremature == 0 -> "Full-term birth (40 weeks). No age adjustment required."
            chronoMonths >= 24 -> "Most pediatricians transition from adjusted age to chronological age after 24 months."
            else -> "Use adjusted age when tracking developmental milestones and growth charts during the first 2 years."
        }
        return PreemieAdjustedAgeResult(
            chronologicalWeeks = chronoWeeks,
            correctedWeeks = correctedWeeks,
            chronologicalMonths = chronoMonths,
            chronologicalDaysRem = chronoRemDays,
            correctedMonths = corrMonths,
            correctedDaysRem = corrRemDays,
            weeksPremature = weeksPremature,
            guidanceNote = note
        )
    }

    fun calculateHeartAndMetabolicAge(
        chronologicalAge: Int,
        restingHeartRate: Int,
        weeklyExerciseMinutes: Int,
        sleepHours: Float,
        smoker: Boolean
    ): HeartMetabolicResult {
        var heartDelta = 0.0
        var metabolicDelta = 0.0

        // Resting HR adjustment (60-65 optimal)
        heartDelta += when {
            restingHeartRate <= 58 -> -3.5
            restingHeartRate <= 66 -> -1.5
            restingHeartRate <= 74 -> 0.5
            restingHeartRate <= 84 -> 3.0
            else -> 6.0
        }

        // Exercise volume (WHO guideline: 150+ min/wk)
        val exerciseMod = when {
            weeklyExerciseMinutes >= 240 -> -4.0
            weeklyExerciseMinutes >= 150 -> -2.5
            weeklyExerciseMinutes >= 75 -> 0.0
            weeklyExerciseMinutes >= 30 -> 2.5
            else -> 5.0
        }
        heartDelta += exerciseMod
        metabolicDelta += exerciseMod * 1.15

        // Sleep quality window (7-9h optimal)
        val sleepMod = when {
            sleepHours in 7.0f..9.0f -> -1.5
            sleepHours in 6.0f..7.0f || sleepHours in 9.0f..10.0f -> 1.0
            else -> 3.5
        }
        heartDelta += sleepMod * 0.8
        metabolicDelta += sleepMod * 1.2

        if (smoker) {
            heartDelta += 7.5
            metabolicDelta += 5.0
        }

        val heartAge = (chronologicalAge + heartDelta).roundToInt().coerceAtLeast(16)
        val metabolicAge = (chronologicalAge + metabolicDelta).roundToInt().coerceAtLeast(16)
        val avgDelta = ((heartAge - chronologicalAge) + (metabolicAge - chronologicalAge)) / 2

        val (rating, summary) = when {
            avgDelta <= -3 -> "Optimal Longevity Profile" to "Your cardiovascular and metabolic indicators track younger than your chronological age."
            avgDelta <= 1 -> "Aligned Baseline" to "Your lifestyle markers track closely with your calendar age. Consistent aerobic exercise can push this younger."
            avgDelta <= 4 -> "Elevated Strain" to "Increasing weekly movement toward 150+ minutes and prioritizing 7–8h sleep can lower biological age."
            else -> "High Cardiovascular Load" to "Lifestyle risk factors suggest elevated biological wear. Consult a healthcare professional for clinical ASCVD screening."
        }

        return HeartMetabolicResult(
            chronologicalAge = chronologicalAge,
            heartAge = heartAge,
            metabolicAge = metabolicAge,
            deltaYears = avgDelta,
            ratingLabel = rating,
            summary = summary
        )
    }

    fun calculateGradeLevel(birthDate: SimpleDate, referenceDate: SimpleDate = SimpleDate.today()): GradeLevelResult {
        if (birthDate > referenceDate) {
            return GradeLevelResult(
                chronologicalAge = 0,
                estimatedGrade = "Not Yet Born",
                schoolStage = "Future Date Selected",
                expectedGraduationYear = birthDate.year + if (birthDate.month > 9 || (birthDate.month == 9 && birthDate.day > 1)) 19 else 18,
                note = "Selected birth date is in the future. Choose a past birth date to estimate current school grade."
            )
        }
        // US standard Sept 1 school year cutoff
        val schoolYearStartYear = if (referenceDate.month >= 8) referenceDate.year else referenceDate.year - 1
        val cutoffDate = SimpleDate(schoolYearStartYear, 9, 1)
        val ageAtCutoff = if (birthDate > cutoffDate) -1 else calculatePeriod(birthDate, cutoffDate).first
        val currentAge = calculatePeriod(birthDate, referenceDate).first

        val (grade, stage) = when {
            ageAtCutoff < 3 -> "Early Childhood" to "Pre-School Prep"
            ageAtCutoff == 3 -> "Preschool (Pre-K 3)" to "Early Childhood"
            ageAtCutoff == 4 -> "Pre-Kindergarten (Pre-K 4)" to "Early Childhood"
            ageAtCutoff == 5 -> "Kindergarten" to "Elementary School"
            ageAtCutoff in 6..10 -> "Grade ${ageAtCutoff - 5}" to "Elementary School"
            ageAtCutoff in 11..13 -> "Grade ${ageAtCutoff - 5}" to "Middle School"
            ageAtCutoff == 14 -> "9th Grade (Freshman)" to "High School"
            ageAtCutoff == 15 -> "10th Grade (Sophomore)" to "High School"
            ageAtCutoff == 16 -> "11th Grade (Junior)" to "High School"
            ageAtCutoff == 17 -> "12th Grade (Senior)" to "High School"
            ageAtCutoff in 18..21 -> "College Year ${ageAtCutoff - 17}" to "Higher Education"
            else -> "Post-Secondary / Adult" to "Graduated"
        }

        // Standard Sept 1 cutoff: born on/before Sept 1 starts K at age 5 -> graduates at birthYear + 18;
        // born after Sept 1 starts K the next fall -> graduates at birthYear + 19.
        val bornAfterSept1 = birthDate.month > 9 || (birthDate.month == 9 && birthDate.day > 1)
        val gradYear = birthDate.year + if (bornAfterSept1) 19 else 18
        return GradeLevelResult(
            chronologicalAge = currentAge,
            estimatedGrade = grade,
            schoolStage = stage,
            expectedGraduationYear = gradYear,
            note = "Based on the standard September 1 US school district cutoff for the $schoolYearStartYear–${schoolYearStartYear + 1} academic year."
        )
    }

    fun westernZodiac(month: Int, day: Int): ZodiacInfo {
        return when {
            (month == 3 && day >= 21) || (month == 4 && day <= 19) -> ZodiacInfo("Aries", "Fire", "Mar 21 – Apr 19")
            (month == 4 && day >= 20) || (month == 5 && day <= 20) -> ZodiacInfo("Taurus", "Earth", "Apr 20 – May 20")
            (month == 5 && day >= 21) || (month == 6 && day <= 20) -> ZodiacInfo("Gemini", "Air", "May 21 – Jun 20")
            (month == 6 && day >= 21) || (month == 7 && day <= 22) -> ZodiacInfo("Cancer", "Water", "Jun 21 – Jul 22")
            (month == 7 && day >= 23) || (month == 8 && day <= 22) -> ZodiacInfo("Leo", "Fire", "Jul 23 – Aug 22")
            (month == 8 && day >= 23) || (month == 9 && day <= 22) -> ZodiacInfo("Virgo", "Earth", "Aug 23 – Sep 22")
            (month == 9 && day >= 23) || (month == 10 && day <= 22) -> ZodiacInfo("Libra", "Air", "Sep 23 – Oct 22")
            (month == 10 && day >= 23) || (month == 11 && day <= 21) -> ZodiacInfo("Scorpio", "Water", "Oct 23 – Nov 21")
            (month == 11 && day >= 22) || (month == 12 && day <= 21) -> ZodiacInfo("Sagittarius", "Fire", "Nov 22 – Dec 21")
            (month == 12 && day >= 22) || (month == 1 && day <= 19) -> ZodiacInfo("Capricorn", "Earth", "Dec 22 – Jan 19")
            (month == 1 && day >= 20) || (month == 2 && day <= 18) -> ZodiacInfo("Aquarius", "Air", "Jan 20 – Feb 18")
            else -> ZodiacInfo("Pisces", "Water", "Feb 19 – Mar 20")
        }
    }

    fun chineseZodiac(year: Int): ChineseZodiacInfo {
        val animals = listOf(
            "Rat", "Ox", "Tiger", "Rabbit", "Dragon", "Snake",
            "Horse", "Goat", "Monkey", "Rooster", "Dog", "Pig"
        )
        val elements = listOf("Wood", "Fire", "Earth", "Metal", "Water")
        val idx = ((year - 4) % 12 + 12) % 12
        val elemIdx = (((year - 4) % 10 + 10) % 10) / 2
        return ChineseZodiacInfo(animals[idx], elements[elemIdx])
    }

    fun birthstoneForMonth(month: Int): String = when (month) {
        1 -> "Garnet"
        2 -> "Amethyst"
        3 -> "Aquamarine"
        4 -> "Diamond"
        5 -> "Emerald"
        6 -> "Pearl / Alexandrite"
        7 -> "Ruby"
        8 -> "Peridot"
        9 -> "Sapphire"
        10 -> "Opal / Tourmaline"
        11 -> "Topaz / Citrine"
        12 -> "Turquoise / Tanzanite"
        else -> "Garnet"
    }

    fun generationForYear(year: Int): GenerationInfo = when {
        year >= 2025 -> GenerationInfo("Gen Beta", "2025 – Present")
        year >= 2013 -> GenerationInfo("Gen Alpha", "2013 – 2024")
        year >= 1997 -> GenerationInfo("Gen Z", "1997 – 2012")
        year >= 1981 -> GenerationInfo("Millennial", "1981 – 1996")
        year >= 1965 -> GenerationInfo("Gen X", "1965 – 1980")
        year >= 1946 -> GenerationInfo("Baby Boomer", "1946 – 1964")
        year >= 1928 -> GenerationInfo("Silent Generation", "1928 – 1945")
        else -> GenerationInfo("Greatest Generation", "Before 1928")
    }
}
