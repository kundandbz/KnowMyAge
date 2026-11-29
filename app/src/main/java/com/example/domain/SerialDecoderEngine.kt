package com.example.domain

import androidx.compose.runtime.Immutable
import java.util.Calendar
import kotlin.math.max

enum class SafetyStatus {
    SAFE,
    INSPECT_SOON,
    EXPIRED
}

@Immutable
data class DecoderResult(
    val success: Boolean,
    val title: String,
    val manufactureDateLabel: String,
    val ageSummary: String,
    val expectedLifespan: String,
    val status: SafetyStatus,
    val statusLabel: String,
    val details: String,
    val guidance: String
)

enum class ApplianceBrand(
    val displayName: String,
    val category: String,
    val formatHint: String,
    val sampleSerial: String,
    val expectedLifespanYears: Int
) {
    RHEEM("Rheem / Ruud", "Water Heater & HVAC", "MMYY + plant + digits (e.g. 0819F12345)", "0819F48210", 10),
    BRADFORD_WHITE("Bradford White", "Water Heater", "2-letter Year+Month prefix (e.g. UA12345678)", "UD48291044", 10),
    AO_SMITH("A.O. Smith", "Water Heater", "YYWW + digits (e.g. 2134109822)", "2134109822", 10),
    CARRIER("Carrier / Bryant", "Furnace & AC", "WWYY + factory code (e.g. 1819E12345)", "1819E88412", 16),
    GOODMAN("Goodman / Amana", "Furnace & AC", "YYMM + 6 digits (e.g. 2007123456)", "2007449201", 15),
    LENNOX("Lennox", "HVAC System", "Plant(2)+Year(2)+Month(A-M) (e.g. 5821C44210)", "5821C44210", 16),
    TRANE("Trane / Amer. Std.", "HVAC System", "YY + WW + digits (e.g. 19244K21AA)", "19244K21AA", 16),
    WHIRLPOOL("Whirlpool / Maytag", "Kitchen & Laundry", "Plant + YearCode + WW (e.g. CD1818920)", "CD1818920", 11)
}

enum class SafetyItemType(
    val displayName: String,
    val ruleBadge: String,
    val defaultYears: Int,
    val warnBeforeYears: Double,
    val description: String
) {
    SMOKE_DETECTOR("Smoke Detector", "NFPA 72 • 10 Years", 10, 1.5, "Ionization and photoelectric sensors lose sensitivity after 10 years from manufacture date."),
    PROPANE_TANK("Propane Cylinder (20 lb)", "DOT • 12-Yr Initial", 12, 1.5, "Standard DOT BBQ cylinders require requalification 12 years after manufacture, then every 5 years."),
    CAR_SEAT("Child Car Seat", "FMVSS • 6–10 Years", 7, 1.0, "Plastics fatigue under thermal cycling and safety standards evolve; check base stamp for exact 6–10 yr limit."),
    FIRE_EXTINGUISHER("Fire Extinguisher", "NFPA 10 • 12 Years", 12, 1.5, "Disposable units expire at 12 years; rechargeable cylinders require hydrostatic testing every 12 years."),
    HELMET_BIKE_MOTO("Bike / Moto Helmet", "Snell / DOT • 5 Years", 5, 0.8, "EPS impact foam, adhesives, and resins degrade from sweat, UV exposure, and temperature cycles.")
}

enum class VintageItemType(
    val displayName: String,
    val hint: String,
    val sampleCode: String
) {
    ZIPPO("Zippo Lighter", "Month (A–L) + Year (II–XVI or 01–26), e.g. G 08 or C XV", "G 08"),
    GIBSON("Gibson USA Guitar", "8 or 9 digit serial (YDDDYPPP), e.g. 91454321", "91454321"),
    MARTIN("Martin Guitar", "Numeric serial (e.g. 1245800)", "1245800"),
    FENDER_AMP("Fender Amp Date Code", "2-letter Year+Month code (e.g. JE or ML)", "JE"),
    YAMAHA_PIANO("Yamaha Piano", "Japan serial number (e.g. 5420100)", "5420100"),
    SINGER("Singer Sewing Machine", "1–2 letter prefix (e.g. G, AD, AE, EF)", "AD")
}

object SerialDecoderEngine {

    private val MONTH_NAMES = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    private fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)
    private fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    private fun ageText(mfgYear: Int, mfgMonth: Int?): Pair<Double, String> {
        val cy = currentYear()
        val cm = currentMonth()
        val totalMonths = if (mfgMonth != null) {
            max(0, (cy - mfgYear) * 12 + (cm - mfgMonth))
        } else {
            max(0, (cy - mfgYear) * 12)
        }
        val years = totalMonths / 12
        val remMonths = totalMonths % 12
        val ageDouble = totalMonths / 12.0
        val label = when {
            years == 0 && remMonths == 0 -> "Brand New (< 1 month)"
            years == 0 -> "$remMonths months old"
            remMonths == 0 -> "$years years old"
            else -> "$years yrs, $remMonths mos old"
        }
        return ageDouble to label
    }

    private fun resolveTwoDigitYear(yy: Int): Int {
        val cyShort = currentYear() % 100
        return if (yy <= cyShort) 2000 + yy else 1900 + yy
    }

    fun decodeTireDot(dotCodeRaw: String): DecoderResult {
        val cleaned = dotCodeRaw.trim().filter { it.isDigit() }
        val fourDigit = if (cleaned.length >= 4) cleaned.takeLast(4) else cleaned
        if (fourDigit.length != 4) {
            return invalidResult("Enter the last 4 digits of the Tire DOT code (WWYY), e.g., 2421.")
        }
        val week = fourDigit.substring(0, 2).toIntOrNull() ?: return invalidResult("Invalid week digits.")
        val yy = fourDigit.substring(2, 4).toIntOrNull() ?: return invalidResult("Invalid year digits.")
        if (week !in 1..53) {
            return invalidResult("Week must be between 01 and 53 (found $week).")
        }
        val year = resolveTwoDigitYear(yy)
        val approxMonth = (((week - 1) * 12) / 52 + 1).coerceIn(1, 12)
        val (ageYears, ageLabel) = ageText(year, approxMonth)

        val (status, statusLabel, guidance) = when {
            ageYears >= 10.0 -> Triple(
                SafetyStatus.EXPIRED,
                "EXPIRED — Replace Immediately",
                "NHTSA & tire manufacturers recommend replacing tires at 10 years regardless of remaining tread depth due to rubber oxidation."
            )
            ageYears >= 6.0 -> Triple(
                SafetyStatus.INSPECT_SOON,
                "INSPECT — Aging Compound (6+ yrs)",
                "Schedule annual professional sidewall & dry-rot inspections. Plan replacement before reaching 10 years."
            )
            else -> Triple(
                SafetyStatus.SAFE,
                "WITHIN SERVICE WINDOW",
                "Tire rubber age is within standard service guidelines. Continue monitoring tread depth (≥ 2/32\") and proper PSI."
            )
        }

        return DecoderResult(
            success = true,
            title = "Tire DOT Code: $fourDigit",
            manufactureDateLabel = "Week $week of $year (${MONTH_NAMES[approxMonth - 1]} $year)",
            ageSummary = ageLabel,
            expectedLifespan = "6 yrs inspect • 10 yrs max",
            status = status,
            statusLabel = statusLabel,
            details = "DOT 4-digit timestamp decoded: Production week #$week in calendar year $year.",
            guidance = guidance
        )
    }

    fun decodeCarBattery(codeRaw: String): DecoderResult {
        val cleaned = codeRaw.trim().uppercase().replace(" ", "").replace("-", "")
        if (cleaned.length < 2) {
            return invalidResult("Enter a battery date code like D23 (Month Letter A–L + Year Digit(s)).")
        }
        val monthChar = cleaned[0]
        // Standard BCI month letters skip 'I' to avoid confusion with '1': A=Jan..H=Aug, J=Sep..M=Dec
        if (monthChar == 'I') {
            return invalidResult("Standard BCI battery codes skip the letter 'I' (to avoid confusion with '1'). Use A–H (Jan–Aug) or J–M (Sep–Dec).")
        }
        val monthMap = mapOf(
            'A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5, 'F' to 6,
            'G' to 7, 'H' to 8, 'J' to 9, 'K' to 10, 'L' to 11, 'M' to 12
        )
        val month = monthMap[monthChar]
            ?: return invalidResult("First character must be a BCI month letter (A–H for Jan–Aug, J–M for Sep–Dec).")

        val yearDigits = cleaned.drop(1).takeWhile { it.isDigit() }
        if (yearDigits.isEmpty()) {
            return invalidResult("Include 1 or 2 year digits after the month letter (e.g., D23 or F4).")
        }
        val year = when (yearDigits.length) {
            1 -> {
                val d = yearDigits.toInt()
                val cy = currentYear()
                var candidate = (cy / 10) * 10 + d
                if (candidate > cy) candidate -= 10
                candidate
            }
            else -> resolveTwoDigitYear(yearDigits.take(2).toInt())
        }

        val (ageYears, ageLabel) = ageText(year, month)
        val (status, statusLabel, guidance) = when {
            ageYears >= 5.0 -> Triple(
                SafetyStatus.EXPIRED,
                "REPLACEMENT DUE (5+ yrs)",
                "Automotive lead-acid & AGM batteries typically fail between 3–5 years. Load-test CCA immediately before winter or summer extremes."
            )
            ageYears >= 3.0 -> Triple(
                SafetyStatus.INSPECT_SOON,
                "LOAD TEST RECOMMENDED",
                "Battery has entered its aging window (3–5 years). Check cold-cranking amps (CCA) and clean terminal corrosion."
            )
            else -> Triple(
                SafetyStatus.SAFE,
                "HEALTHY AGE RANGE",
                "Battery is within its prime 3-year service window under normal charging conditions."
            )
        }

        return DecoderResult(
            success = true,
            title = "Car Battery Code: $cleaned",
            manufactureDateLabel = "${MONTH_NAMES[month - 1]} $year",
            ageSummary = ageLabel,
            expectedLifespan = "3–5 years average",
            status = status,
            statusLabel = statusLabel,
            details = "BCI date stamp '$monthChar' = ${MONTH_NAMES[month - 1]}, year code '$yearDigits' = $year.",
            guidance = guidance
        )
    }

    fun evaluateSafetyItem(item: SafetyItemType, manufactureDate: SimpleDate, customLifespanYears: Int = item.defaultYears): DecoderResult {
        val today = SimpleDate.today()
        if (manufactureDate > today) {
            return invalidResult("Manufacture date (${manufactureDate.formatMedium()}) cannot be in the future. Pick the date stamped on the item.")
        }
        val expDate = SimpleDate(
            year = manufactureDate.year + customLifespanYears,
            month = manufactureDate.month,
            day = minOf(manufactureDate.day, AgeCalculatorEngine.daysInMonth(manufactureDate.year + customLifespanYears, manufactureDate.month))
        )
        val daysRemaining = AgeCalculatorEngine.daysBetween(today, expDate)
        val yearsRemaining = daysRemaining / 365.25

        val (status, statusLabel, guidance) = when {
            daysRemaining <= 0 -> Triple(
                SafetyStatus.EXPIRED,
                "EXPIRED (${-daysRemaining} days overdue)",
                "This ${item.displayName.lowercase()} has exceeded its $customLifespanYears-year safety lifespan. Replace or recertify immediately."
            )
            yearsRemaining <= item.warnBeforeYears -> Triple(
                SafetyStatus.INSPECT_SOON,
                "EXPIRES SOON (${String.format(java.util.Locale.US, "%.1f", yearsRemaining)} yrs left)",
                "Schedule replacement or requalification before ${expDate.formatMedium()}."
            )
            else -> Triple(
                SafetyStatus.SAFE,
                "COMPLIANT (${String.format(java.util.Locale.US, "%.1f", yearsRemaining)} yrs remaining)",
                "Item is within its safety window through ${expDate.formatMedium()}."
            )
        }

        val (y, m, _) = AgeCalculatorEngine.calculatePeriod(manufactureDate, today)
        return DecoderResult(
            success = true,
            title = item.displayName,
            manufactureDateLabel = "Manufactured: ${manufactureDate.formatMedium()}",
            ageSummary = "$y yrs, $m mos old • Expires ${expDate.formatMedium()}",
            expectedLifespan = "$customLifespanYears years (${item.ruleBadge})",
            status = status,
            statusLabel = statusLabel,
            details = item.description,
            guidance = guidance
        )
    }

    fun decodeApplianceSerial(brand: ApplianceBrand, rawSerial: String): DecoderResult {
        val s = rawSerial.trim().uppercase().replace(" ", "").replace("-", "")
        if (s.length < 4) {
            return invalidResult("Enter at least 4 characters from the rating plate serial number (e.g., ${brand.sampleSerial}).")
        }

        var decodedYear: Int? = null
        var decodedMonth: Int? = null
        var formatNote = ""

        when (brand) {
            ApplianceBrand.RHEEM -> {
                // Format: MMYY + letter + digits (e.g. 0819F48210)
                val mm = s.substring(0, 2).toIntOrNull()
                val yy = s.substring(2, 4).toIntOrNull()
                if (mm != null && mm in 1..12 && yy != null) {
                    decodedMonth = mm
                    decodedYear = resolveTwoDigitYear(yy)
                    formatNote = "Rheem MMYY format: Month $mm, Year $decodedYear."
                } else if (s.length >= 5) {
                    // Alternate letter-prefix style like Q3819... (Q + WW + YY)
                    val ww = s.substring(1, 3).toIntOrNull()
                    val yy2 = s.substring(3, 5).toIntOrNull()
                    if (ww != null && ww in 1..53 && yy2 != null) {
                        decodedYear = resolveTwoDigitYear(yy2)
                        decodedMonth = (((ww - 1) * 12) / 52 + 1).coerceIn(1, 12)
                        formatNote = "Rheem Plant+WWYY format: Week $ww of $decodedYear."
                    }
                }
            }
            ApplianceBrand.BRADFORD_WHITE -> {
                // 1st letter = Year (20-yr cycle skipping I, O, Q, R, U, V -> actually standard cycle:
                // A=2004/2024, B=2005/2025, C=2006/2026, D=2007, E=2008, F=2009, G=2010, H=2011,
                // J=2012, K=2013, L=2014, M=2015, N=2016, P=2017, S=2018, T=2019, W=2020, X=2021, Y=2022, Z=2023)
                // Also support U=2021 alternate notation used in older charts
                val yearMap = mapOf(
                    'A' to 2024, 'B' to 2025, 'C' to 2026, 'D' to 2007, 'E' to 2008,
                    'F' to 2009, 'G' to 2010, 'H' to 2011, 'J' to 2012, 'K' to 2013,
                    'L' to 2014, 'M' to 2015, 'N' to 2016, 'P' to 2017, 'S' to 2018,
                    'T' to 2019, 'U' to 2021, 'W' to 2020, 'X' to 2021, 'Y' to 2022, 'Z' to 2023
                )
                val monthMap = mapOf(
                    'A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5, 'F' to 6,
                    'G' to 7, 'H' to 8, 'J' to 9, 'K' to 10, 'L' to 11, 'M' to 12
                )
                val y = yearMap[s[0]]
                val m = monthMap[s[1]]
                if (y != null && m != null) {
                    decodedYear = y
                    decodedMonth = m
                    formatNote = "Bradford White 2-letter code: '${s[0]}' = $y, '${s[1]}' = ${MONTH_NAMES[m - 1]}."
                }
            }
            ApplianceBrand.AO_SMITH -> {
                // YYWW format (2008+)
                val yy = s.substring(0, 2).toIntOrNull()
                val ww = s.substring(2, 4).toIntOrNull()
                if (yy != null && ww != null && ww in 1..53) {
                    decodedYear = resolveTwoDigitYear(yy)
                    decodedMonth = (((ww - 1) * 12) / 52 + 1).coerceIn(1, 12)
                    formatNote = "A.O. Smith YYWW format: Year $decodedYear, Week $ww."
                } else {
                    // Legacy Letter + YY format (e.g. M07...)
                    val mMap = mapOf('A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5, 'F' to 6, 'G' to 7, 'H' to 8, 'J' to 9, 'K' to 10, 'L' to 11, 'M' to 12)
                    val m = mMap[s[0]]
                    val yLegacy = s.substring(1, 3).toIntOrNull()
                    if (m != null && yLegacy != null) {
                        decodedMonth = m
                        decodedYear = resolveTwoDigitYear(yLegacy)
                        formatNote = "A.O. Smith legacy Month+YY format."
                    }
                }
            }
            ApplianceBrand.CARRIER -> {
                // WWYY format (first 2 digits = week, next 2 = year)
                val ww = s.substring(0, 2).toIntOrNull()
                val yy = s.substring(2, 4).toIntOrNull()
                if (ww != null && ww in 1..53 && yy != null) {
                    decodedYear = resolveTwoDigitYear(yy)
                    decodedMonth = (((ww - 1) * 12) / 52 + 1).coerceIn(1, 12)
                    formatNote = "Carrier/Bryant WWYY format: Week $ww of $decodedYear."
                }
            }
            ApplianceBrand.GOODMAN -> {
                // YYMM format (first 2 digits = year, next 2 = month)
                val yy = s.substring(0, 2).toIntOrNull()
                val mm = s.substring(2, 4).toIntOrNull()
                if (yy != null && mm != null && mm in 1..12) {
                    decodedYear = resolveTwoDigitYear(yy)
                    decodedMonth = mm
                    formatNote = "Goodman/Amana YYMM format: ${MONTH_NAMES[mm - 1]} $decodedYear."
                }
            }
            ApplianceBrand.LENNOX -> {
                // Plant(2 digits) + Year(2 digits) + Month Letter (A-M skipping I)
                if (s.length >= 5) {
                    val yy = s.substring(2, 4).toIntOrNull()
                    val mMap = mapOf('A' to 1, 'B' to 2, 'C' to 3, 'D' to 4, 'E' to 5, 'F' to 6, 'G' to 7, 'H' to 8, 'J' to 9, 'K' to 10, 'L' to 11, 'M' to 12)
                    val m = mMap[s[4]]
                    if (yy != null && m != null) {
                        decodedYear = resolveTwoDigitYear(yy)
                        decodedMonth = m
                        formatNote = "Lennox Plant(${s.take(2)})+YY+Month format: ${MONTH_NAMES[m - 1]} $decodedYear."
                    }
                }
            }
            ApplianceBrand.TRANE -> {
                // Modern 2010+: First 2 digits = Year, digits 3-4 = Week
                val yy = s.substring(0, 2).toIntOrNull()
                val ww = s.substring(2, 4).toIntOrNull()
                if (yy != null && ww != null && ww in 1..53) {
                    decodedYear = resolveTwoDigitYear(yy)
                    decodedMonth = (((ww - 1) * 12) / 52 + 1).coerceIn(1, 12)
                    formatNote = "Trane/American Standard YYWW format: Week $ww of $decodedYear."
                }
            }
            ApplianceBrand.WHIRLPOOL -> {
                // 2nd character = year code (authentic Whirlpool 2000-2026 table), chars 3-4 = week
                val yearMap = mapOf(
                    'K' to 2000, 'L' to 2001, 'M' to 2002, 'P' to 2003, 'R' to 2004,
                    'S' to 2005, 'T' to 2006, 'U' to 2007, 'W' to 2008, 'X' to 2009,
                    '0' to 2010, '1' to 2011, '2' to 2012, '3' to 2013, '4' to 2014,
                    '5' to 2015, '6' to 2016, '7' to 2017, '8' to 2018, '9' to 2019,
                    'A' to 2020, 'B' to 2021, 'C' to 2022, 'D' to 2023, 'E' to 2024,
                    'F' to 2025, 'G' to 2026
                )
                val y = yearMap[s[1]]
                val ww = s.substring(2, 4).toIntOrNull()
                if (y != null && ww != null && ww in 1..53) {
                    decodedYear = y
                    decodedMonth = (((ww - 1) * 12) / 52 + 1).coerceIn(1, 12)
                    formatNote = "Whirlpool/Maytag Plant(${s[0]})+Year(${s[1]})+Week($ww) format."
                }
            }
        }

        if (decodedYear == null) {
            return invalidResult("Could not match ${brand.displayName} pattern. Expected: ${brand.formatHint}")
        }

        val (ageYears, ageLabel) = ageText(decodedYear, decodedMonth)
        val lifespan = brand.expectedLifespanYears
        val (status, statusLabel, guidance) = when {
            ageYears >= lifespan -> Triple(
                SafetyStatus.EXPIRED,
                "PAST TYPICAL LIFESPAN ($lifespan+ yrs)",
                "Unit has exceeded the typical $lifespan-year service life for ${brand.category.lowercase()}. Budget for proactive replacement to prevent failure."
            )
            ageYears >= lifespan * 0.75 -> Triple(
                SafetyStatus.INSPECT_SOON,
                "AGING UNIT — Schedule Inspection",
                "Approaching the end of typical $lifespan-year life. Annual maintenance and efficiency checks recommended."
            )
            else -> Triple(
                SafetyStatus.SAFE,
                "OPTIMAL SERVICE LIFE",
                "Unit is well within its expected $lifespan-year operational lifespan."
            )
        }

        val mfgLabel = if (decodedMonth != null) "${MONTH_NAMES[decodedMonth - 1]} $decodedYear" else "$decodedYear"
        return DecoderResult(
            success = true,
            title = "${brand.displayName} • $s",
            manufactureDateLabel = mfgLabel,
            ageSummary = ageLabel,
            expectedLifespan = "$lifespan years typical (${brand.category})",
            status = status,
            statusLabel = statusLabel,
            details = formatNote,
            guidance = guidance
        )
    }

    fun decodeVintageSerial(type: VintageItemType, rawInput: String): DecoderResult {
        val input = rawInput.trim().uppercase()
        if (input.isEmpty()) return invalidResult("Enter a code or serial number (e.g., ${type.sampleCode}).")

        return when (type) {
            VintageItemType.ZIPPO -> decodeZippo(input)
            VintageItemType.GIBSON -> decodeGibson(input)
            VintageItemType.MARTIN -> decodeMartin(input)
            VintageItemType.FENDER_AMP -> decodeFenderAmp(input)
            VintageItemType.YAMAHA_PIANO -> decodeYamahaPiano(input)
            VintageItemType.SINGER -> decodeSinger(input)
        }
    }

    private fun decodeZippo(input: String): DecoderResult {
        val parts = input.split(" ", "-", "/").filter { it.isNotBlank() }
        val monthToken = if (parts.size >= 2) parts[0] else input.take(1)
        val yearPart = if (parts.size >= 2) parts[1] else input.drop(1).trim()
        val monthChar = if (monthToken.length == 1) monthToken[0] else null
        val maxTwoDigit = currentYear() % 100
        if (monthChar == null || monthChar !in 'A'..'L' || yearPart.isEmpty()) {
            return invalidResult("Format: Month letter (A–L) + Year (II–XVI or 01–$maxTwoDigit), e.g., 'G 08' or 'C XV'.")
        }
        val month = (monthChar - 'A') + 1
        val romanYears = mapOf(
            "II" to 1986, "III" to 1987, "IV" to 1988, "V" to 1989, "VI" to 1990,
            "VII" to 1991, "VIII" to 1992, "IX" to 1993, "X" to 1994, "XI" to 1995,
            "XII" to 1996, "XIII" to 1997, "XIV" to 1998, "XV" to 1999, "XVI" to 2000
        )
        val year = romanYears[yearPart] ?: yearPart.toIntOrNull()?.let {
            when {
                it in 1..maxTwoDigit -> 2000 + it
                it in 1933..currentYear() -> it
                else -> null
            }
        } ?: return invalidResult("Unrecognized Zippo year '$yearPart'. Use Roman II–XVI (1986–2000) or 01–$maxTwoDigit (2001–${currentYear()}).")

        val (_, ageLabel) = ageText(year, month)
        return DecoderResult(
            success = true,
            title = "Zippo Bradford, PA Stamp",
            manufactureDateLabel = "${MONTH_NAMES[month - 1]} $year",
            ageSummary = ageLabel,
            expectedLifespan = "Collectible • Lifetime Guarantee",
            status = SafetyStatus.SAFE,
            statusLabel = if (year <= 2000) "VINTAGE ROMAN ERA" else "MODERN STAMP ERA",
            details = "Left stamp '$monthChar' = ${MONTH_NAMES[month - 1]}; Right stamp '$yearPart' = $year.",
            guidance = "Check matching insert date stamp — original matched inserts carry higher collector value."
        )
    }

    private fun decodeGibson(input: String): DecoderResult {
        val digits = input.filter { it.isDigit() }
        if (digits.length != 8 && digits.length != 9) {
            return invalidResult("Gibson USA standard serials have 8 digits (1977–2005) or 9 digits (2005+), e.g. 91454321.")
        }
        val y1 = digits[0]
        val ddd = digits.substring(1, 4).toIntOrNull() ?: return invalidResult("Invalid day-of-year digits.")
        val y2 = digits[4]
        val yy = "$y1$y2".toIntOrNull() ?: return invalidResult("Invalid year digits.")
        val year = if (yy >= 77) 1900 + yy else 2000 + yy
        if (year > currentYear()) {
            return invalidResult("Decoded year $year is in the future. Standard Gibson YDDDY serials cover 1977–${currentYear()}.")
        }
        val maxDayOfYear = if (AgeCalculatorEngine.isLeapYear(year)) 366 else 365
        if (ddd !in 1..maxDayOfYear) {
            return invalidResult("Day of year (digits 2–4) must be 001–$maxDayOfYear for $year (found $ddd).")
        }
        val rank = digits.takeLast(3).toInt()
        val plant = if (rank < 500) "Kalamazoo / Bozeman" else "Nashville, TN"

        val cal = Calendar.getInstance().apply {
            isLenient = false
            set(Calendar.YEAR, year)
            set(Calendar.DAY_OF_YEAR, ddd)
        }
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val (_, ageLabel) = ageText(year, month)

        return DecoderResult(
            success = true,
            title = "Gibson USA Serial #$digits",
            manufactureDateLabel = "${MONTH_NAMES[month - 1]} $day, $year",
            ageSummary = ageLabel,
            expectedLifespan = "Heirloom Instrument",
            status = SafetyStatus.SAFE,
            statusLabel = if (year < 2000) "VINTAGE ERA ($year)" else "MODERN USA ($year)",
            details = "YDDDY format decoded: Year $year, Day #$ddd of year, Production Rank #$rank ($plant).",
            guidance = "Verify headstock 'Made in USA' stamp and original potentiometer date codes for authentication."
        )
    }

    private fun decodeMartin(input: String): DecoderResult {
        val num = input.filter { it.isDigit() }.toLongOrNull()
            ?: return invalidResult("Enter numeric Martin Guitar serial (e.g., 1245800).")
        if (num < 8000L || num > 3_500_000L) {
            return invalidResult("Martin serial #$num is outside the standard 1898–2026 registry range (8,000 – 3,500,000).")
        }
        val ranges = listOf(
            8000L to 1898, 15000L to 1920, 45000L to 1930, 75000L to 1940,
            117000L to 1950, 175000L to 1960, 271000L to 1970, 429000L to 1980,
            500000L to 1990, 770000L to 2000, 1100000L to 2005, 1470000L to 2010,
            1930000L to 2015, 2400000L to 2020, 2750000L to 2024, 3000000L to 2026
        )
        var matchedYear = 2026
        for (i in ranges.indices) {
            if (num <= ranges[i].first) {
                matchedYear = if (i == 0) ranges[0].second else {
                    val (prevS, prevY) = ranges[i - 1]
                    val (curS, curY) = ranges[i]
                    val frac = (num - prevS).toDouble() / max(1L, curS - prevS).toDouble()
                    (prevY + frac * (curY - prevY)).toInt()
                }
                break
            }
        }
        val (_, ageLabel) = ageText(matchedYear, null)
        return DecoderResult(
            success = true,
            title = "C.F. Martin & Co. #$num",
            manufactureDateLabel = "Approx. $matchedYear",
            ageSummary = ageLabel,
            expectedLifespan = "Collectible Acoustic",
            status = SafetyStatus.SAFE,
            statusLabel = if (matchedYear <= 1969) "PRE-1970 GOLDEN/VINTAGE" else "NAZARETH PA PRODUCTION",
            details = "Interpolated from C.F. Martin sequential neck-block registry table.",
            guidance = "Check the interior neck block stamp to confirm model designation alongside serial number."
        )
    }

    private fun decodeFenderAmp(input: String): DecoderResult {
        val letters = input.filter { it.isLetter() }
        if (letters.length < 2) return invalidResult("Enter 2-letter Fender Tube Chart date code (e.g., JE = May 1999).")
        val yChar = letters[0]
        val mChar = letters[1]
        val month = (mChar - 'A') + 1
        if (month !in 1..12) return invalidResult("Second letter must be A–L representing Jan–Dec.")
        val yearOffset = yChar - 'A'
        if (yearOffset !in 0..25) return invalidResult("Invalid year letter.")
        val year = 1990 + yearOffset
        val (_, ageLabel) = ageText(year, month)
        return DecoderResult(
            success = true,
            title = "Fender Amp Code '$yChar$mChar'",
            manufactureDateLabel = "${MONTH_NAMES[month - 1]} $year",
            ageSummary = ageLabel,
            expectedLifespan = "Serviceable Amplifier",
            status = SafetyStatus.SAFE,
            statusLabel = "FENDER QA STAMP",
            details = "Post-1990 2-letter Fender QA chart code: '$yChar' = $year (or ${year - 39} for 1951–1969 tweed/blackface), '$mChar' = ${MONTH_NAMES[month - 1]}.",
            guidance = "Vintage amps over 25 years old should have electrolytic filter capacitors inspected by a tech."
        )
    }

    private fun decodeYamahaPiano(input: String): DecoderResult {
        val num = input.filter { it.isDigit() }.toLongOrNull()
            ?: return invalidResult("Enter numeric Yamaha Japan serial (e.g., 5420100).")
        if (num < 10_000L || num > 7_500_000L) {
            return invalidResult("Yamaha Hamamatsu serial #$num is outside the 1950–2026 registry range (10,000 – 7,500,000).")
        }
        val milestones = listOf(
            50000L to 1953, 150000L to 1960, 1000000L to 1970, 3100000L to 1980,
            4800000L to 1990, 5850000L to 2000, 6280000L to 2010, 6520000L to 2020, 6700000L to 2026
        )
        var year = 2026
        for (i in milestones.indices) {
            if (num <= milestones[i].first) {
                year = if (i == 0) milestones[0].second else {
                    val (ps, py) = milestones[i - 1]
                    val (cs, cy) = milestones[i]
                    val frac = (num - ps).toDouble() / max(1L, cs - ps).toDouble()
                    (py + frac * (cy - py)).toInt()
                }
                break
            }
        }
        val (_, ageLabel) = ageText(year, null)
        return DecoderResult(
            success = true,
            title = "Yamaha Piano #$num",
            manufactureDateLabel = "Approx. $year (Hamamatsu, Japan)",
            ageSummary = ageLabel,
            expectedLifespan = "50–75+ years with maintenance",
            status = SafetyStatus.SAFE,
            statusLabel = "HAMAMATSU REGISTRY",
            details = "Matched against Yamaha Japan cast-iron plate production milestones.",
            guidance = "Note: Serial numbers starting with 'T' (Thomaston, GA), 'J' (Jakarta), or 'H' (Hangzhou) use separate regional series."
        )
    }

    private fun decodeSinger(input: String): DecoderResult {
        val prefix = input.takeWhile { it.isLetter() }
        val table = mapOf(
            "G" to Triple("1910–1924", "Elizabethport, NJ", "Classic Cast-Iron Era"),
            "AA" to Triple("1924–1926", "Elizabethport, NJ", "Early Electric/Treadle"),
            "AB" to Triple("1926–1927", "Elizabethport, NJ", "Roaring Twenties"),
            "AC" to Triple("1927–1929", "Elizabethport, NJ", "Art Deco Era"),
            "AD" to Triple("1929–1935", "Elizabethport, NJ", "Featherweight & 66 Era"),
            "AE" to Triple("1935–1939", "Elizabethport, NJ", "Pre-War Production"),
            "AF" to Triple("1939–1941", "Elizabethport, NJ", "Early WWII Era"),
            "AG" to Triple("1941–1946", "Elizabethport, NJ", "Wartime / Post-War"),
            "AH" to Triple("1946–1948", "Elizabethport, NJ", "Post-War Boom"),
            "AJ" to Triple("1948–1950", "Elizabethport, NJ", "Mid-Century Classic"),
            "AK" to Triple("1950–1953", "Elizabethport, NJ", "201 & 221 Golden Era"),
            "AL" to Triple("1953–1955", "Elizabethport, NJ", "1950s Aluminum/Iron"),
            "EA" to Triple("1935–1938", "Clydebank, Scotland", "Scottish Factory"),
            "EB" to Triple("1938–1940", "Clydebank, Scotland", "Scottish Factory"),
            "EC" to Triple("1940–1946", "Clydebank, Scotland", "Scottish Factory"),
            "ED" to Triple("1946–1948", "Clydebank, Scotland", "Scottish Factory"),
            "EE" to Triple("1948–1950", "Clydebank, Scotland", "Scottish Factory"),
            "EF" to Triple("1950–1952", "Clydebank, Scotland", "Scottish Factory"),
            "EG" to Triple("1952–1954", "Clydebank, Scotland", "Scottish Factory")
        )
        val match = table[prefix] ?: return invalidResult("Prefix '$prefix' not found. Try G, AA–AL (USA) or EA–EG (Scotland).")
        return DecoderResult(
            success = true,
            title = "Singer Prefix '$prefix'",
            manufactureDateLabel = match.first,
            ageSummary = "Factory: ${match.second}",
            expectedLifespan = "Mechanical Heirloom",
            status = SafetyStatus.SAFE,
            statusLabel = match.third.uppercase(),
            details = "Matched Singer Manufacturing Co. serial allocation prefix '$prefix'.",
            guidance = "All-metal vintage Singer machines can run indefinitely when properly oiled with clear sewing machine oil."
        )
    }

    private fun invalidResult(msg: String) = DecoderResult(
        success = false,
        title = "Check Input Format",
        manufactureDateLabel = "—",
        ageSummary = "—",
        expectedLifespan = "—",
        status = SafetyStatus.INSPECT_SOON,
        statusLabel = "FORMAT NEEDED",
        details = msg,
        guidance = ""
    )
}
