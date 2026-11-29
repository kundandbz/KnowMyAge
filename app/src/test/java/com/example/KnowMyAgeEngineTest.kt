package com.example

import com.example.domain.AgeCalculatorEngine
import com.example.domain.ApplianceBrand
import com.example.domain.DogSize
import com.example.domain.PetAgeEngine
import com.example.domain.PetSpecies
import com.example.domain.SafetyItemType
import com.example.domain.SafetyStatus
import com.example.domain.ScienceSpaceEngine
import com.example.domain.SerialDecoderEngine
import com.example.domain.SimpleDate
import com.example.domain.TreeSpecies
import com.example.domain.VintageItemType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KnowMyAgeEngineTest {

    @Test
    fun chronologicalAge_exactPeriodAndZodiac() {
        val dob = SimpleDate(1995, 6, 15)
        val target = SimpleDate(2025, 6, 15)
        val result = AgeCalculatorEngine.calculateChronologicalAge(
            birthDate = dob,
            targetDate = target,
            nowMillis = 0L,
            useLiveClock = false
        )
        assertTrue(result.isValid)
        assertEquals(30, result.years)
        assertEquals(0, result.months)
        assertEquals(0, result.days)
        assertEquals("Gemini", result.westernZodiac.sign)
        assertEquals("Pig", result.chineseZodiac.animal)
        assertEquals("Millennial", result.generation.name)
    }

    @Test
    fun chronologicalAge_leapDayBirthdayAndFutureInvalid() {
        val leapDob = SimpleDate(1996, 2, 29)
        val nonLeapTarget = SimpleDate(2025, 2, 28)
        val leapRes = AgeCalculatorEngine.calculateChronologicalAge(leapDob, nonLeapTarget, 0L, false)
        assertTrue(leapRes.isValid)
        assertEquals(28, leapRes.years)
        assertEquals(11, leapRes.months)
        assertEquals(30, leapRes.days)

        val invalidRes = AgeCalculatorEngine.calculateChronologicalAge(
            birthDate = SimpleDate(2030, 1, 1),
            targetDate = SimpleDate(2025, 1, 1),
            nowMillis = 0L,
            useLiveClock = false
        )
        assertFalse(invalidRes.isValid)
    }

    @Test
    fun gradeLevel_respectsSept1CutoffForGraduationYear() {
        val ref = SimpleDate(2025, 10, 1)
        val beforeCutoff = AgeCalculatorEngine.calculateGradeLevel(SimpleDate(2015, 8, 20), ref)
        val afterCutoff = AgeCalculatorEngine.calculateGradeLevel(SimpleDate(2015, 10, 5), ref)
        assertEquals(2033, beforeCutoff.expectedGraduationYear)
        assertEquals(2034, afterCutoff.expectedGraduationYear)
    }

    @Test
    fun tireAndBatteryDecoders_validateFormatsAndSkipI() {
        val expired = SerialDecoderEngine.decodeTireDot("0814")
        assertTrue(expired.success)
        assertEquals(SafetyStatus.EXPIRED, expired.status)
        assertTrue(expired.manufactureDateLabel.contains("2014"))

        val invalidWeek = SerialDecoderEngine.decodeTireDot("5522")
        assertFalse(invalidWeek.success)

        // BCI battery codes skip letter I
        val batteryI = SerialDecoderEngine.decodeCarBattery("I23")
        assertFalse(batteryI.success)

        val batteryJ = SerialDecoderEngine.decodeCarBattery("J23")
        assertTrue(batteryJ.success)
        assertTrue(batteryJ.manufactureDateLabel.startsWith("September"))
    }

    @Test
    fun safetyEvaluator_rejectsFutureManufactureDate() {
        val future = SimpleDate(2099, 1, 1)
        val res = SerialDecoderEngine.evaluateSafetyItem(SafetyItemType.SMOKE_DETECTOR, future)
        assertFalse(res.success)
    }

    @Test
    fun applianceDecoders_parseAllBrandsAndRejectShortRheem() {
        ApplianceBrand.entries.forEach { brand ->
            val res = SerialDecoderEngine.decodeApplianceSerial(brand, brand.sampleSerial)
            assertTrue("Expected sample for ${brand.displayName} to decode", res.success)
        }
        // Short 4-char plant-prefixed Rheem serial lacks 2nd year digit
        assertFalse(SerialDecoderEngine.decodeApplianceSerial(ApplianceBrand.RHEEM, "Q381").success)
    }

    @Test
    fun vintageDecoders_parseAllSamplesAndRejectInvalidEdgeCases() {
        VintageItemType.entries.forEach { item ->
            val res = SerialDecoderEngine.decodeVintageSerial(item, item.sampleCode)
            assertTrue("Expected vintage sample for ${item.displayName} to decode", res.success)
        }
        // Gibson non-leap year day 366 (1995 is not leap: 93665123)
        assertFalse(SerialDecoderEngine.decodeVintageSerial(VintageItemType.GIBSON, "93665123").success)
        // Gibson future year (yy=70 -> 2070)
        assertFalse(SerialDecoderEngine.decodeVintageSerial(VintageItemType.GIBSON, "71200123").success)
        // Zippo malformed two-letter month token
        assertFalse(SerialDecoderEngine.decodeVintageSerial(VintageItemType.ZIPPO, "AB 08").success)
        // Martin & Yamaha out-of-range serials
        assertFalse(SerialDecoderEngine.decodeVintageSerial(VintageItemType.MARTIN, "12").success)
        assertFalse(SerialDecoderEngine.decodeVintageSerial(VintageItemType.YAMAHA_PIANO, "99").success)
    }

    @Test
    fun petAndScienceEngines_produceExpectedRanges() {
        val dog = PetAgeEngine.calculateHumanYears(PetSpecies.DOG, 5.0, DogSize.MEDIUM)
        assertTrue(dog.humanEquivalentYears > 35.0)
        assertTrue((dog.dnaEpigeneticYears ?: 0.0) > 50.0)

        val c14 = ScienceSpaceEngine.calculateCarbon14(50.0)
        assertEquals(5730L, c14.estimatedYearsBp)

        val tree = ScienceSpaceEngine.calculateTreeAge(31.4159, true, false, TreeSpecies.WHITE_OAK)
        assertEquals(50, tree.estimatedYears)
    }
}
