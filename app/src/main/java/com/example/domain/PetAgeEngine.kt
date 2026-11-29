package com.example.domain

import androidx.compose.runtime.Immutable
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt

enum class PetSpecies(
    val displayName: String,
    val category: String,
    val avgLifespanYears: String,
    val formulaSummary: String
) {
    DOG("Dog", "Canine", "10–15 yrs", "UCSD DNA Methylation + AVMA Size Curve"),
    CAT("Cat", "Feline", "12–18 yrs", "AAFP / AAHA Feline Life Stage Curve"),
    RABBIT("Rabbit", "Small Pet", "8–12 yrs", "House Rabbit Society Maturity Curve"),
    PARROT_SMALL("Budgie / Cockatiel", "Avian", "10–20 yrs", "Psittacine Small-Parrot Scaling"),
    PARROT_LARGE("African Grey / Macaw", "Avian", "45–65 yrs", "Long-Lived Avian Parity Curve"),
    FISH_GOLDFISH("Goldfish / Koi", "Aquatic", "10–30 yrs", "Cyprinid Lifespan Normalization"),
    FISH_BETTA("Betta Fish", "Aquatic", "3–5 yrs", "Short-Cycle Tropical Scaling"),
    TURTLE("Slider / Box Turtle", "Reptile", "25–40 yrs", "Chelonian Longevity Index"),
    HORSE("Horse", "Equine", "25–30 yrs", "Equine Dental & Maturity Curve")
}

enum class DogSize(val label: String, val weightRange: String, val adultRatePerYear: Double) {
    SMALL("Small", "Under 20 lbs", 4.0),
    MEDIUM("Medium", "21–50 lbs", 4.7),
    LARGE("Large", "51–90 lbs", 5.5),
    GIANT("Giant", "Over 90 lbs", 6.8)
}

@Immutable
data class PetAgeResult(
    val humanEquivalentYears: Double,
    val dnaEpigeneticYears: Double?,
    val lifeStage: String,
    val milestoneNote: String,
    val reversePetYearsForHuman: Double? = null
)

object PetAgeEngine {

    fun calculateHumanYears(
        species: PetSpecies,
        petAgeYears: Double,
        dogSize: DogSize = DogSize.MEDIUM
    ): PetAgeResult {
        val age = max(0.1, petAgeYears)
        return when (species) {
            PetSpecies.DOG -> {
                // AVMA size-calibrated curve
                val sizeAdjusted = when {
                    age <= 1.0 -> age * 15.0
                    age <= 2.0 -> 15.0 + (age - 1.0) * 9.0
                    else -> 24.0 + (age - 2.0) * dogSize.adultRatePerYear
                }
                // UCSD 2020 DNA Methylation formula: 16 * ln(age) + 31 (valid for >= 1 yr)
                val dnaAge = if (age >= 0.5) (16.0 * ln(age) + 31.0).coerceAtLeast(1.0) else age * 15.0
                val stage = when {
                    age < 1.0 -> "Puppy"
                    age < 3.0 -> "Young Adult"
                    age < 7.0 -> "Mature Adult"
                    age < 10.0 -> "Senior"
                    else -> "Geriatric"
                }
                val note = when (stage) {
                    "Puppy" -> "Rapid skeletal growth, core vaccinations, and critical socialization window."
                    "Young Adult" -> "Peak physical vitality; transition to adult maintenance nutrition."
                    "Mature Adult" -> "Annual wellness panels and dental checkups maintain optimal health."
                    "Senior" -> "Consider biannual bloodwork, joint support, and senior mobility care."
                    else -> "Gentle daily enrichment, orthopedic bedding, and close veterinary monitoring."
                }
                PetAgeResult(sizeAdjusted, dnaAge, stage, note)
            }
            PetSpecies.CAT -> {
                // Official AAFP / AAHA Feline curve
                val human = when {
                    age <= 1.0 -> age * 15.0
                    age <= 2.0 -> 15.0 + (age - 1.0) * 9.0
                    else -> 24.0 + (age - 2.0) * 4.0
                }
                val stage = when {
                    age < 1.0 -> "Kitten"
                    age < 3.0 -> "Young Adult"
                    age < 7.0 -> "Prime Adult"
                    age < 11.0 -> "Mature"
                    age < 15.0 -> "Senior"
                    else -> "Super Senior"
                }
                val note = when (stage) {
                    "Kitten" -> "High caloric needs and rapid neurological & behavioral development."
                    "Young Adult", "Prime Adult" -> "Peak agility; indoor enrichment and weight monitoring prevent metabolic disease."
                    "Mature" -> "Watch kidney markers, hydration, and subtle changes in jumping habits."
                    else -> "Biannual senior wellness checks for renal, thyroid, and joint health."
                }
                PetAgeResult(human, null, stage, note)
            }
            PetSpecies.RABBIT -> {
                val human = when {
                    age <= 1.0 -> age * 21.0
                    else -> 21.0 + (age - 1.0) * 6.0
                }
                val stage = when {
                    age < 1.0 -> "Juvenile"
                    age < 5.0 -> "Adult"
                    age < 8.0 -> "Senior"
                    else -> "Elderly"
                }
                PetAgeResult(human, null, stage, "Unlimited timothy hay, GI motility monitoring, and regular dental checks.")
            }
            PetSpecies.PARROT_SMALL -> {
                val human = when {
                    age <= 1.0 -> age * 12.0
                    else -> 12.0 + (age - 1.0) * 4.5
                }
                val stage = if (age < 1.0) "Juvenile" else if (age < 8.0) "Adult" else "Senior"
                PetAgeResult(human, null, stage, "Small parrots mature within their first year and thrive on varied pelleted + fresh diets.")
            }
            PetSpecies.PARROT_LARGE -> {
                val human = age * 1.35
                val stage = when {
                    age < 4.0 -> "Juvenile"
                    age < 35.0 -> "Prime Adult"
                    else -> "Senior"
                }
                PetAgeResult(human, null, stage, "Large parrots share near-human lifespans and require decades of cognitive enrichment.")
            }
            PetSpecies.FISH_GOLDFISH -> {
                val human = age * 4.2
                val stage = if (age < 2.0) "Juvenile" else if (age < 12.0) "Adult" else "Senior"
                PetAgeResult(human, null, stage, "Proper tank volume and filtration allow goldfish and koi to live 15–30+ years.")
            }
            PetSpecies.FISH_BETTA -> {
                val human = age * 19.5
                val stage = if (age < 0.7) "Juvenile" else if (age < 2.5) "Adult" else "Senior"
                PetAgeResult(human, null, stage, "Heated (78–80°F) filtered aquariums maximize betta longevity and fin health.")
            }
            PetSpecies.TURTLE -> {
                val human = age * 2.3
                val stage = if (age < 5.0) "Hatchling / Juvenile" else if (age < 25.0) "Adult" else "Senior"
                PetAgeResult(human, null, stage, "UVB lighting, clean basking platforms, and calcium balance support multi-decade life.")
            }
            PetSpecies.HORSE -> {
                val human = when {
                    age <= 1.0 -> age * 6.5
                    age <= 4.0 -> 6.5 + (age - 1.0) * 4.5
                    else -> 20.0 + (age - 4.0) * 2.5
                }
                val stage = when {
                    age < 2.0 -> "Foal / Yearling"
                    age < 5.0 -> "Young Horse"
                    age < 18.0 -> "Prime Working Adult"
                    else -> "Senior Equine"
                }
                PetAgeResult(human, null, stage, "Annual equine dental floating, hoof care, and forage-first nutrition sustain senior horses.")
            }
        }
    }

    fun calculateReversePetYears(
        species: PetSpecies,
        humanAgeYears: Double,
        dogSize: DogSize = DogSize.MEDIUM
    ): Double {
        val h = max(1.0, humanAgeYears)
        return when (species) {
            PetSpecies.DOG -> when {
                h <= 15.0 -> h / 15.0
                h <= 24.0 -> 1.0 + (h - 15.0) / 9.0
                else -> 2.0 + (h - 24.0) / dogSize.adultRatePerYear
            }
            PetSpecies.CAT -> when {
                h <= 15.0 -> h / 15.0
                h <= 24.0 -> 1.0 + (h - 15.0) / 9.0
                else -> 2.0 + (h - 24.0) / 4.0
            }
            PetSpecies.RABBIT -> if (h <= 21.0) h / 21.0 else 1.0 + (h - 21.0) / 6.0
            PetSpecies.PARROT_SMALL -> if (h <= 12.0) h / 12.0 else 1.0 + (h - 12.0) / 4.5
            PetSpecies.PARROT_LARGE -> h / 1.35
            PetSpecies.FISH_GOLDFISH -> h / 4.2
            PetSpecies.FISH_BETTA -> h / 19.5
            PetSpecies.TURTLE -> h / 2.3
            PetSpecies.HORSE -> when {
                h <= 6.5 -> h / 6.5
                h <= 20.0 -> 1.0 + (h - 6.5) / 4.5
                else -> 4.0 + (h - 20.0) / 2.5
            }
        }
    }

    fun dogDnaInverse(humanYears: Double): Double {
        return exp((humanYears - 31.0) / 16.0).coerceAtLeast(0.1)
    }

    fun formatYears(v: Double): String {
        val rounded = (v * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) "${rounded.toInt()}" else "$rounded"
    }
}
