package com.example.domain

import kotlin.math.log10
import kotlin.math.roundToInt

enum class BiologicalSex(val label: String) {
    MALE("Male"),
    FEMALE("Female")
}

enum class ActivityLevel(val label: String, val multiplier: Double) {
    SEDENTARY("Sedentary", 1.2),
    LIGHT("Light (1–3d/wk)", 1.375),
    MODERATE("Moderate (3–5d/wk)", 1.55),
    ACTIVE("Active (6–7d/wk)", 1.725),
    VERY_ACTIVE("Athlete", 1.9)
}

enum class HealthCategoryLevel {
    LOW, OPTIMAL, ELEVATED, HIGH
}

enum class FitnessGoal(val label: String, val calorieDeltaKcal: Int, val weeklyRateKg: Double) {
    CUT_AGGRESSIVE("Aggressive Cut (−500 kcal)", -500, -0.45),
    CUT_MILD("Mild Fat Loss (−300 kcal)", -300, -0.27),
    MAINTAIN("Maintain Weight", 0, 0.0),
    LEAN_BULK("Lean Gain (+250 kcal)", 250, 0.23)
}

data class MacroPlanResult(
    val goal: FitnessGoal,
    val targetCaloriesKcal: Int,
    val calorieDeltaKcal: Int,
    val proteinGrams: Int,
    val carbsGrams: Int,
    val fatGrams: Int,
    val proteinCalories: Int,
    val carbsCalories: Int,
    val fatCalories: Int,
    val proteinPercent: Int,
    val carbsPercent: Int,
    val fatPercent: Int
)

data class HealthMetricsResult(
    val bmi: Double,
    val bmiCategory: String,
    val bmiLevel: HealthCategoryLevel,
    val healthyWeightMinKg: Double,
    val healthyWeightMaxKg: Double,
    val bodyFatPercent: Double,
    val bodyFatCategory: String,
    val bodyFatLevel: HealthCategoryLevel,
    val bodyFatMethod: String,
    val fatMassKg: Double,
    val leanBodyMassKg: Double,
    val boneMassKg: Double,
    val boneMassPercent: Double,
    val boneMassCategory: String,
    val boneMassLevel: HealthCategoryLevel,
    val muscleMassKg: Double,
    val muscleMassPercent: Double,
    val muscleMassCategory: String,
    val muscleMassLevel: HealthCategoryLevel,
    val bodyWaterLiters: Double,
    val bodyWaterPercent: Double,
    val bodyWaterCategory: String,
    val bodyWaterLevel: HealthCategoryLevel,
    val idealBodyWeightKg: Double,
    val waistToHipRatio: Double?,
    val whrCategory: String?,
    val whrLevel: HealthCategoryLevel?,
    val dailyWaterLiters: Double,
    val dailyProteinGrams: Int,
    val visceralFatRating: Int,
    val visceralFatCategory: String,
    val visceralFatLevel: HealthCategoryLevel,
    val waistToHeightRatio: Double,
    val estimatedBodyAge: Int,
    val bodyAgeDelta: Int,
    val bmrKcal: Int,
    val tdeeKcal: Int
)

/**
 * Offline body composition engine implementing standard published clinical equations:
 * - WHO Body Mass Index (BMI) & Waist-to-Hip Ratio (WHR)
 * - US Navy Circumference Body Fat % (with Deurenberg BMI fallback)
 * - Skeletal / Bone Mineral Mass & Lee (2000) Anthropometric Skeletal Muscle Mass
 * - Watson Total Body Water (TBW) & Devine Ideal Body Weight (IBW)
 * - Waist-to-Height Ratio (WHtR), Visceral Fat Index (1–59 scale), Metabolic Body Age, BMR/TDEE
 */
object HealthCalculatorEngine {

    fun calculate(
        sex: BiologicalSex,
        ageYears: Int,
        heightCm: Double,
        weightKg: Double,
        waistCm: Double?,
        neckCm: Double?,
        hipCm: Double?,
        activityLevel: ActivityLevel
    ): HealthMetricsResult? {
        if (heightCm < 50.0 || weightKg < 15.0 || ageYears < 10 || ageYears > 120) return null

        val heightM = heightCm / 100.0
        val bmi = weightKg / (heightM * heightM)

        val (bmiCategory, bmiLevel) = when {
            bmi < 18.5 -> "Underweight" to HealthCategoryLevel.LOW
            bmi < 25.0 -> "Normal" to HealthCategoryLevel.OPTIMAL
            bmi < 30.0 -> "Overweight" to HealthCategoryLevel.ELEVATED
            else -> "Obese" to HealthCategoryLevel.HIGH
        }

        val healthyMinKg = 18.5 * heightM * heightM
        val healthyMaxKg = 24.9 * heightM * heightM

        // Body Fat %: Prefer US Navy circumference method when valid inputs exist, else Deurenberg equation
        val navyBf = computeUsNavyBodyFat(sex, heightCm, waistCm, neckCm, hipCm)
        val (rawBf, bfMethod) = if (navyBf != null && navyBf in 3.0..65.0) {
            navyBf to "US Navy Method"
        } else {
            val sexFactor = if (sex == BiologicalSex.MALE) 1 else 0
            val deurenberg = (1.20 * bmi) + (0.23 * ageYears) - (10.8 * sexFactor) - 5.4
            deurenberg.coerceIn(3.0, 65.0) to "Deurenberg Formula"
        }

        val (bfCategory, bfLevel) = classifyBodyFat(sex, rawBf)
        val fatMassKg = weightKg * (rawBf / 100.0)
        val leanMassKg = (weightKg - fatMassKg).coerceAtLeast(0.0)

        // Dry Bone / Skeleton Mass (kg & %) calibrated to clinical BIA bone-mass norms
        val boneMassKg = when (sex) {
            BiologicalSex.MALE -> (0.048 * leanMassKg + 0.008 * heightCm - 1.15).coerceIn(1.5, 5.4)
            BiologicalSex.FEMALE -> (0.044 * leanMassKg + 0.007 * heightCm - 1.05).coerceIn(1.2, 4.3)
        }
        val boneMassPercent = (boneMassKg / weightKg) * 100.0
        val expectedBoneKg = when (sex) {
            BiologicalSex.MALE -> when {
                weightKg < 65.0 -> 2.66
                weightKg <= 95.0 -> 3.29
                else -> 3.69
            }
            BiologicalSex.FEMALE -> when {
                weightKg < 50.0 -> 1.95
                weightKg <= 75.0 -> 2.40
                else -> 2.95
            }
        }
        val (boneMassCategory, boneMassLevel) = when {
            boneMassKg < expectedBoneKg * 0.85 -> "Low" to HealthCategoryLevel.LOW
            boneMassKg > expectedBoneKg * 1.12 -> "Strong" to HealthCategoryLevel.OPTIMAL
            else -> "Healthy" to HealthCategoryLevel.OPTIMAL
        }

        // Skeletal Muscle Mass (Lee et al. 2000 height-weight equation, bounded physically inside LBM)
        val sexInt = if (sex == BiologicalSex.MALE) 1.0 else 0.0
        val rawSmm = 0.244 * weightKg + 7.80 * heightM + 6.6 * sexInt - 0.098 * ageYears - 3.3
        val maxPhysicalSmm = (leanMassKg - boneMassKg - 1.5).coerceAtLeast(leanMassKg * 0.45)
        val minPhysicalSmm = (leanMassKg * 0.35).coerceAtMost(maxPhysicalSmm)
        val muscleMassKg = rawSmm.coerceIn(minPhysicalSmm, maxPhysicalSmm)
        val muscleMassPercent = (muscleMassKg / weightKg) * 100.0
        val (muscleCategory, muscleLevel) = classifyMusclePercent(sex, muscleMassPercent)

        // Total Body Water (Watson equation)
        val rawTbwLiters = when (sex) {
            BiologicalSex.MALE ->
                2.447 - (0.09156 * ageYears) + (0.1074 * heightCm) + (0.3362 * weightKg)
            BiologicalSex.FEMALE ->
                -2.097 + (0.1069 * heightCm) + (0.2466 * weightKg)
        }
        val bodyWaterLiters = rawTbwLiters.coerceIn(10.0, weightKg * 0.78)
        val bodyWaterPercent = (bodyWaterLiters / weightKg) * 100.0
        val (waterCategory, waterLevel) = when (sex) {
            BiologicalSex.MALE -> when {
                bodyWaterPercent < 50.0 -> "Low" to HealthCategoryLevel.LOW
                bodyWaterPercent <= 65.0 -> "Optimal" to HealthCategoryLevel.OPTIMAL
                else -> "High" to HealthCategoryLevel.ELEVATED
            }
            BiologicalSex.FEMALE -> when {
                bodyWaterPercent < 45.0 -> "Low" to HealthCategoryLevel.LOW
                bodyWaterPercent <= 60.0 -> "Optimal" to HealthCategoryLevel.OPTIMAL
                else -> "High" to HealthCategoryLevel.ELEVATED
            }
        }

        // Devine Ideal Body Weight (kg)
        val inchesOverFiveFeet = ((heightCm / 2.54) - 60.0).coerceAtLeast(-12.0)
        val rawIbw = if (sex == BiologicalSex.MALE) {
            50.0 + 2.3 * inchesOverFiveFeet
        } else {
            45.5 + 2.3 * inchesOverFiveFeet
        }
        val idealBodyWeightKg = rawIbw.coerceAtLeast(healthyMinKg * 0.9)

        // Waist-to-Height Ratio & Visceral Fat Rating (1–59 scale, healthy <= 12)
        val effectiveWaistCm = waistCm?.takeIf { it > 35.0 }
            ?: estimateWaistFromBmi(sex, bmi, heightCm)
        val whtr = effectiveWaistCm / heightCm

        // Waist-to-Hip Ratio (WHO guidelines) when hip measurement is provided
        val whr = hipCm?.takeIf { it > 45.0 }?.let { effectiveWaistCm / it }
        val (whrCategory, whrLevel) = if (whr != null) {
            when (sex) {
                BiologicalSex.MALE -> when {
                    whr < 0.90 -> "Low Risk" to HealthCategoryLevel.OPTIMAL
                    whr < 1.00 -> "Moderate" to HealthCategoryLevel.ELEVATED
                    else -> "High Risk" to HealthCategoryLevel.HIGH
                }
                BiologicalSex.FEMALE -> when {
                    whr < 0.80 -> "Low Risk" to HealthCategoryLevel.OPTIMAL
                    whr < 0.85 -> "Moderate" to HealthCategoryLevel.ELEVATED
                    else -> "High Risk" to HealthCategoryLevel.HIGH
                }
            }
        } else {
            null to null
        }

        val visceralRaw = when (sex) {
            BiologicalSex.MALE ->
                (0.55 * bmi) + (0.14 * ageYears) + (28.0 * (whtr - 0.45)) - 9.5
            BiologicalSex.FEMALE ->
                (0.48 * bmi) + (0.12 * ageYears) + (26.0 * (whtr - 0.43)) - 9.8
        }
        val visceralRating = visceralRaw.roundToInt().coerceIn(1, 59)
        val (visceralCategory, visceralLevel) = when {
            visceralRating <= 9 -> "Healthy" to HealthCategoryLevel.OPTIMAL
            visceralRating <= 12 -> "Acceptable" to HealthCategoryLevel.OPTIMAL
            visceralRating <= 15 -> "Elevated" to HealthCategoryLevel.ELEVATED
            else -> "High Risk" to HealthCategoryLevel.HIGH
        }

        // Mifflin-St Jeor BMR & TDEE
        val bmr = if (sex == BiologicalSex.MALE) {
            (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears) + 5.0
        } else {
            (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * ageYears) - 161.0
        }.coerceAtLeast(800.0)
        val tdee = bmr * activityLevel.multiplier

        // Daily Hydration & Protein targets scaled by activity
        val hydrationMlPerKg = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 31.0
            ActivityLevel.LIGHT -> 33.0
            ActivityLevel.MODERATE -> 36.0
            ActivityLevel.ACTIVE -> 40.0
            ActivityLevel.VERY_ACTIVE -> 44.0
        }
        val dailyWaterLiters = (weightKg * hydrationMlPerKg / 1000.0).coerceIn(1.2, 6.5)

        val proteinPerKg = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 0.9
            ActivityLevel.LIGHT -> 1.15
            ActivityLevel.MODERATE -> 1.4
            ActivityLevel.ACTIVE -> 1.6
            ActivityLevel.VERY_ACTIVE -> 1.85
        }
        val dailyProteinGrams = (weightKg * proteinPerKg).roundToInt().coerceAtLeast(30)

        // Estimated Metabolic / Body Age
        val idealBf = if (sex == BiologicalSex.MALE) 15.0 + (ageYears - 20).coerceAtLeast(0) * 0.12
        else 23.0 + (ageYears - 20).coerceAtLeast(0) * 0.12
        val bfPenalty = (rawBf - idealBf) * 0.65
        val bmiPenalty = when {
            bmi < 18.5 -> (18.5 - bmi) * 1.1
            bmi > 24.9 -> (bmi - 24.9) * 0.85
            else -> -1.0
        }
        val visceralPenalty = ((visceralRating - 8).coerceAtLeast(0)) * 0.7
        val activityBonus = when (activityLevel) {
            ActivityLevel.SEDENTARY -> 2.0
            ActivityLevel.LIGHT -> 0.5
            ActivityLevel.MODERATE -> -1.5
            ActivityLevel.ACTIVE -> -3.0
            ActivityLevel.VERY_ACTIVE -> -4.5
        }
        val bodyAge = (ageYears + bfPenalty + bmiPenalty + visceralPenalty + activityBonus)
            .roundToInt()
            .coerceIn(14, 95)

        return HealthMetricsResult(
            bmi = bmi,
            bmiCategory = bmiCategory,
            bmiLevel = bmiLevel,
            healthyWeightMinKg = healthyMinKg,
            healthyWeightMaxKg = healthyMaxKg,
            bodyFatPercent = rawBf,
            bodyFatCategory = bfCategory,
            bodyFatLevel = bfLevel,
            bodyFatMethod = bfMethod,
            fatMassKg = fatMassKg,
            leanBodyMassKg = leanMassKg,
            boneMassKg = boneMassKg,
            boneMassPercent = boneMassPercent,
            boneMassCategory = boneMassCategory,
            boneMassLevel = boneMassLevel,
            muscleMassKg = muscleMassKg,
            muscleMassPercent = muscleMassPercent,
            muscleMassCategory = muscleCategory,
            muscleMassLevel = muscleLevel,
            bodyWaterLiters = bodyWaterLiters,
            bodyWaterPercent = bodyWaterPercent,
            bodyWaterCategory = waterCategory,
            bodyWaterLevel = waterLevel,
            idealBodyWeightKg = idealBodyWeightKg,
            waistToHipRatio = whr,
            whrCategory = whrCategory,
            whrLevel = whrLevel,
            dailyWaterLiters = dailyWaterLiters,
            dailyProteinGrams = dailyProteinGrams,
            visceralFatRating = visceralRating,
            visceralFatCategory = visceralCategory,
            visceralFatLevel = visceralLevel,
            waistToHeightRatio = whtr,
            estimatedBodyAge = bodyAge,
            bodyAgeDelta = bodyAge - ageYears,
            bmrKcal = bmr.roundToInt(),
            tdeeKcal = tdee.roundToInt()
        )
    }

    fun calculateMacroPlan(
        tdeeKcal: Int,
        weightKg: Double,
        goal: FitnessGoal
    ): MacroPlanResult? {
        if (tdeeKcal < 600 || weightKg < 15.0) return null
        val targetCalories = (tdeeKcal + goal.calorieDeltaKcal).coerceAtLeast(1200)
        val effectiveDelta = targetCalories - tdeeKcal

        val proteinPerKg = when (goal) {
            FitnessGoal.CUT_AGGRESSIVE -> 2.1
            FitnessGoal.CUT_MILD -> 1.9
            FitnessGoal.MAINTAIN -> 1.6
            FitnessGoal.LEAN_BULK -> 1.8
        }
        val maxProteinGrams = ((targetCalories * 0.42) / 4.0).roundToInt()
        val proteinGrams = (weightKg * proteinPerKg).roundToInt().coerceIn(40, maxProteinGrams.coerceAtLeast(40))

        val fatShare = when (goal) {
            FitnessGoal.CUT_AGGRESSIVE -> 0.24
            FitnessGoal.CUT_MILD -> 0.26
            FitnessGoal.MAINTAIN -> 0.28
            FitnessGoal.LEAN_BULK -> 0.25
        }
        val rawFatGrams = ((targetCalories * fatShare) / 9.0).roundToInt().coerceAtLeast(30)
        val minCarbCalories = 160 // 40g minimum carb allocation
        val maxFatCalories = (targetCalories - proteinGrams * 4 - minCarbCalories).coerceAtLeast(270)
        val fatGrams = rawFatGrams.coerceAtMost(maxFatCalories / 9)

        val remainingCarbCalories = (targetCalories - proteinGrams * 4 - fatGrams * 9).coerceAtLeast(0)
        val carbsGrams = (remainingCarbCalories / 4.0).roundToInt().coerceAtLeast(0)

        val proteinCal = proteinGrams * 4
        val fatCal = fatGrams * 9
        val carbsCal = carbsGrams * 4
        val totalMacroCal = (proteinCal + fatCal + carbsCal).coerceAtLeast(1)

        val proteinPct = ((proteinCal * 100.0) / totalMacroCal).roundToInt()
        val fatPct = ((fatCal * 100.0) / totalMacroCal).roundToInt()
        val carbsPct = (100 - proteinPct - fatPct).coerceAtLeast(0)

        return MacroPlanResult(
            goal = goal,
            targetCaloriesKcal = targetCalories,
            calorieDeltaKcal = effectiveDelta,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams,
            proteinCalories = proteinCal,
            carbsCalories = carbsCal,
            fatCalories = fatCal,
            proteinPercent = proteinPct,
            carbsPercent = carbsPct,
            fatPercent = fatPct
        )
    }

    private fun classifyMusclePercent(sex: BiologicalSex, pct: Double): Pair<String, HealthCategoryLevel> {
        return when (sex) {
            BiologicalSex.MALE -> when {
                pct < 33.0 -> "Low" to HealthCategoryLevel.LOW
                pct <= 44.0 -> "Normal" to HealthCategoryLevel.OPTIMAL
                else -> "Athletic" to HealthCategoryLevel.OPTIMAL
            }
            BiologicalSex.FEMALE -> when {
                pct < 24.0 -> "Low" to HealthCategoryLevel.LOW
                pct <= 36.0 -> "Normal" to HealthCategoryLevel.OPTIMAL
                else -> "Athletic" to HealthCategoryLevel.OPTIMAL
            }
        }
    }

    private fun computeUsNavyBodyFat(
        sex: BiologicalSex,
        heightCm: Double,
        waistCm: Double?,
        neckCm: Double?,
        hipCm: Double?
    ): Double? {
        if (waistCm == null || neckCm == null || waistCm <= 35.0 || neckCm <= 20.0) return null
        return when (sex) {
            BiologicalSex.MALE -> {
                val diff = waistCm - neckCm
                if (diff <= 1.0) return null
                495.0 / (1.0324 - 0.19077 * log10(diff) + 0.15456 * log10(heightCm)) - 450.0
            }
            BiologicalSex.FEMALE -> {
                if (hipCm == null || hipCm <= 45.0) return null
                val sum = waistCm + hipCm - neckCm
                if (sum <= 1.0) return null
                495.0 / (1.29579 - 0.35004 * log10(sum) + 0.22100 * log10(heightCm)) - 450.0
            }
        }
    }

    private fun estimateWaistFromBmi(sex: BiologicalSex, bmi: Double, heightCm: Double): Double {
        val ratio = if (sex == BiologicalSex.MALE) {
            0.34 + 0.0072 * bmi
        } else {
            0.31 + 0.0070 * bmi
        }
        return (ratio * heightCm).coerceIn(50.0, 180.0)
    }

    private fun classifyBodyFat(sex: BiologicalSex, bf: Double): Pair<String, HealthCategoryLevel> {
        return when (sex) {
            BiologicalSex.MALE -> when {
                bf < 6.0 -> "Essential" to HealthCategoryLevel.LOW
                bf < 14.0 -> "Athletic" to HealthCategoryLevel.OPTIMAL
                bf < 18.0 -> "Fitness" to HealthCategoryLevel.OPTIMAL
                bf < 25.0 -> "Average" to HealthCategoryLevel.ELEVATED
                else -> "High" to HealthCategoryLevel.HIGH
            }
            BiologicalSex.FEMALE -> when {
                bf < 14.0 -> "Essential" to HealthCategoryLevel.LOW
                bf < 21.0 -> "Athletic" to HealthCategoryLevel.OPTIMAL
                bf < 25.0 -> "Fitness" to HealthCategoryLevel.OPTIMAL
                bf < 32.0 -> "Average" to HealthCategoryLevel.ELEVATED
                else -> "High" to HealthCategoryLevel.HIGH
            }
        }
    }
}
