package dev.neverpaid.health.core.math

import dev.neverpaid.health.domain.model.WorkoutExercise
import kotlin.math.pow
import kotlin.math.round

object StrengthCalculator {

    /**
     * Calculates Estimated 1 Rep Max (E1RM) using the Epley formula.
     * Matches golden calculation vectors from NeverPaidHealth contracts.
     *
     * Reps > 12 are considered unreliable for 1RM estimation and return null.
     */
    fun calculateE1RM(weightKg: Double, reps: Int): Double? {
        if (weightKg <= 0.0 || reps <= 0) return null
        if (reps == 1) return weightKg
        if (reps > 12) return null

        val rawE1rm = weightKg * (1.0 + reps / 30.0)
        return roundToOneDecimal(rawE1rm)
    }

    /**
     * Calculates total training volume in KG.
     * Only completed sets contribute to volume.
     */
    fun calculateVolume(sets: List<SetCalculationInput>): Double {
        val total = sets.filter { it.completed }
            .sumOf { it.weightKg * it.reps }
        return roundToOneDecimal(total)
    }

    /**
     * Body Mass Index (BMI) = weight (kg) / (height (m))^2
     */
    fun calculateBMI(weightKg: Double, heightCm: Double): Double? {
        if (weightKg <= 0.0 || heightCm <= 0.0) return null
        val heightMeters = heightCm / 100.0
        val rawBmi = weightKg / heightMeters.pow(2)
        return roundToOneDecimal(rawBmi)
    }

    /**
     * 7-day rolling moving average of bodyweights.
     */
    fun calculate7DayMovingAverage(weightsKg: List<Double>): Double? {
        if (weightsKg.isEmpty()) return null
        val slice = weightsKg.takeLast(7)
        val avg = slice.average()
        return roundToOneDecimal(avg)
    }

    /**
     * Total Daily Energy Expenditure (TDEE) via Mifflin-St Jeor formula.
     */
    fun calculateTDEE(
        weightKg: Double,
        heightCm: Double,
        age: Int,
        isMale: Boolean = true,
        activityMultiplier: Double = 1.55 // Moderate activity (3-5 workouts/wk)
    ): Int {
        if (weightKg <= 0 || heightCm <= 0 || age <= 0) return 2000
        val bmrBase = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        val bmr = if (isMale) bmrBase + 5 else bmrBase - 161
        return round(bmr * activityMultiplier).toInt()
    }

    fun kgToLbs(kg: Double): Double {
        return roundToOneDecimal(kg * 2.20462)
    }

    fun lbsToKg(lbs: Double): Double {
        return roundToOneDecimal(lbs / 2.20462)
    }

    fun formatWeight(weightKg: Double, isKgUnit: Boolean): String {
        val value = if (isKgUnit) roundToOneDecimal(weightKg) else kgToLbs(weightKg)
        val number = value.toString().removeSuffix(".0")
        return "$number ${if (isKgUnit) "kg" else "lb"}"
    }

    fun formatTime(minutes: Int, seconds: Int): String {
        val m = if (minutes < 10) "0$minutes" else "$minutes"
        val s = if (seconds < 10) "0$seconds" else "$seconds"
        return "$m:$s"
    }

    fun formatDuration(hours: Long, minutes: Long, seconds: Long): String {
        val h = if (hours < 10) "0$hours" else "$hours"
        val m = if (minutes < 10) "0$minutes" else "$minutes"
        val s = if (seconds < 10) "0$seconds" else "$seconds"
        return if (hours > 0) "$h:$m:$s" else "$m:$s"
    }

    fun formatVolume(volume: Double): String {
        val rounded = round(volume).toLong()
        return rounded.toString()
    }

    fun formatTonnageK(volume: Double): String {
        val k = (volume / 1000.0).toInt()
        return "${k}k"
    }

    private fun roundToOneDecimal(value: Double): Double {
        return round(value * 10.0) / 10.0
    }
}

data class SetCalculationInput(
    val weightKg: Double,
    val reps: Int,
    val type: String = "normal",
    val completed: Boolean = true,
    val durationSeconds: Int = 0,
    val distanceKm: Double = 0.0
)

data class SimpleWorkoutSummary(
    val completedSets: Int,
    val totalReps: Int,
    val totalVolumeKg: Double,
    val cardioMinutes: Double,
    val cardioDistanceKm: Double,
    val estimatedCalories: Int,
    val workoutCategory: String // "strength", "cardio", "mixed"
)

object SimpleWorkoutMath {
    private val cardioKeywords = listOf(
        "run", "treadmill", "jog", "sprint", "cycl", "bike", "row machine", "rowing", "swim",
        "jump rope", "hiit", "cardio", "stair", "elliptical", "incline walk", "walking",
        "бег", "вело", "кардио", "скакалк", "плаван", "гребл", "ходьб", "эллипс"
    )

    private val durationKeywords = listOf(
        "plank", "stretch", "mobility", "yoga", "hollow hold", "wall sit", "l-sit", "dead hang",
        "планк", "растяжк", "мобильн", "вис на перекладине", "стульчик"
    )

    fun isDurationOnlyExercise(name: String?, measurementType: String? = null): Boolean {
        val mt = measurementType?.lowercase().orEmpty()
        if (mt == "duration" || mt == "seconds") return true
        if (mt == "distance_duration" || mt == "cardio" || mt == "distance_time") return false
        val lower = name?.lowercase().orEmpty()
        if (lower.isEmpty()) return false
        return durationKeywords.any { lower.contains(it) }
    }

    fun isCardioExercise(name: String?, measurementType: String? = null): Boolean {
        val mt = measurementType?.lowercase().orEmpty()
        if (mt == "distance_duration" || mt == "cardio" || mt == "distance_time") {
            return true
        }
        if (mt == "time") {
            return !isDurationOnlyExercise(name, null)
        }
        if (mt == "duration" || mt == "weight_reps" || mt == "bodyweight_reps") {
            if (mt == "duration") return false
            val lower = name?.lowercase() ?: return false
            return cardioKeywords.any { lower.contains(it) }
        }
        val lower = name?.lowercase() ?: return false
        return cardioKeywords.any { lower.contains(it) }
    }

    fun isCardioOrDurationExercise(name: String?, measurementType: String? = null): Boolean {
        val mt = measurementType?.lowercase().orEmpty()
        if (mt in setOf("distance_duration", "cardio", "distance_time", "duration", "time", "seconds")) {
            return true
        }
        return isDurationOnlyExercise(name, measurementType) || isCardioExercise(name, measurementType)
    }

    fun isBodyweightExercise(equipment: String?, measurementType: String? = null): Boolean {
        val mt = measurementType?.lowercase().orEmpty()
        if (mt == "bodyweight_reps") return true
        if (isCardioOrDurationExercise(null, measurementType)) return false
        return equipment?.lowercase() == "bodyweight"
    }

    fun isBarbellPlateEligible(equipment: String?, measurementType: String? = null): Boolean {
        if (isCardioOrDurationExercise(null, measurementType)) return false
        val eq = equipment?.lowercase().orEmpty()
        return eq in setOf("barbell", "smith_machine", "smith", "ez_bar", "trap_bar")
    }

    fun summarizeWorkout(
        exercises: List<WorkoutExercise>,
        fallbackDurationSeconds: Long = 0L
    ): SimpleWorkoutSummary {
        var completedSets = 0
        var totalReps = 0
        var totalVolume = 0.0
        var cardioSeconds = 0.0
        var cardioDistanceKm = 0.0
        var hasStrength = false
        var hasCardio = false

        for (ex in exercises) {
            val isDurationOnly = isDurationOnlyExercise(ex.exerciseName, ex.measurementType)
            val isCardio = !isDurationOnly && isCardioOrDurationExercise(ex.exerciseName, ex.measurementType)
            for (s in ex.sets) {
                if (!s.isCompleted || s.setType == "warmup") continue
                completedSets += 1
                if (isDurationOnly) {
                    hasCardio = true
                    val sec = s.durationSeconds?.takeIf { it > 0 } ?: s.reps.coerceAtLeast(0)
                    cardioSeconds += sec.toDouble()
                } else if (isCardio || (s.durationSeconds ?: 0) > 0 || (s.distanceMeters ?: 0.0) > 0.0) {
                    hasCardio = true
                    val sec = when {
                        (s.durationSeconds ?: 0) > 0 -> (s.durationSeconds ?: 0).toDouble()
                        s.reps > 0 -> s.reps * 60.0
                        else -> 0.0
                    }
                    val km = when {
                        (s.distanceMeters ?: 0.0) > 0.0 -> (s.distanceMeters ?: 0.0) / 1000.0
                        s.weightKg > 0.0 -> s.weightKg
                        else -> 0.0
                    }
                    cardioSeconds += sec
                    cardioDistanceKm += km
                } else {
                    hasStrength = true
                    totalReps += s.reps
                    totalVolume += s.weightKg * s.reps
                }
            }
        }

        val cardioMinutes = round((cardioSeconds / 60.0) * 10.0) / 10.0
        val totalMinutes = if (fallbackDurationSeconds > 0) fallbackDurationSeconds / 60.0 else cardioMinutes + completedSets * 2.0
        val strengthMinutes = (totalMinutes - cardioMinutes).coerceAtLeast(0.0)
        val estimatedCalories = round(strengthMinutes * 5.0 + cardioMinutes * 9.0).toInt()
        val category = when {
            hasCardio && hasStrength -> "mixed"
            hasCardio -> "cardio"
            else -> "strength"
        }

        return SimpleWorkoutSummary(
            completedSets = completedSets,
            totalReps = totalReps,
            totalVolumeKg = round(totalVolume * 10.0) / 10.0,
            cardioMinutes = cardioMinutes,
            cardioDistanceKm = round(cardioDistanceKm * 10.0) / 10.0,
            estimatedCalories = estimatedCalories,
            workoutCategory = category
        )
    }

    fun summarize(
        exercises: List<Pair<String, List<SetCalculationInput>>>,
        fallbackDurationSeconds: Long = 0L
    ): SimpleWorkoutSummary {
        var completedSets = 0
        var totalReps = 0
        var totalVolume = 0.0
        var cardioSeconds = 0.0
        var cardioDistanceKm = 0.0
        var hasStrength = false
        var hasCardio = false

        for ((name, sets) in exercises) {
            val isDur = isDurationOnlyExercise(name)
            val cardio = !isDur && isCardioExercise(name)
            for (s in sets) {
                if (!s.completed || s.type == "warmup") continue
                completedSets += 1
                if (isDur) {
                    hasCardio = true
                    cardioSeconds += if (s.durationSeconds > 0) s.durationSeconds.toDouble() else s.reps.coerceAtLeast(0).toDouble()
                } else if (cardio || s.durationSeconds > 0 || s.distanceKm > 0.0) {
                    hasCardio = true
                    cardioSeconds += if (s.durationSeconds > 0) s.durationSeconds.toDouble()
                    else if (cardio && s.reps > 0) s.reps * 60.0 else 0.0
                    cardioDistanceKm += if (s.distanceKm > 0.0) s.distanceKm
                    else if (cardio && s.weightKg > 0.0) s.weightKg else 0.0
                } else {
                    hasStrength = true
                    totalReps += s.reps
                    totalVolume += s.weightKg * s.reps
                }
            }
        }

        val cardioMinutes = round((cardioSeconds / 60.0) * 10.0) / 10.0
        val totalMinutes = if (fallbackDurationSeconds > 0) fallbackDurationSeconds / 60.0 else cardioMinutes + completedSets * 2.0
        val strengthMinutes = (totalMinutes - cardioMinutes).coerceAtLeast(0.0)
        val estimatedCalories = round(strengthMinutes * 5.0 + cardioMinutes * 9.0).toInt()
        val category = when {
            hasCardio && hasStrength -> "mixed"
            hasCardio -> "cardio"
            else -> "strength"
        }

        return SimpleWorkoutSummary(
            completedSets = completedSets,
            totalReps = totalReps,
            totalVolumeKg = round(totalVolume * 10.0) / 10.0,
            cardioMinutes = cardioMinutes,
            cardioDistanceKm = round(cardioDistanceKm * 10.0) / 10.0,
            estimatedCalories = estimatedCalories,
            workoutCategory = category
        )
    }
}
