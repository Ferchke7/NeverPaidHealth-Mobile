package dev.neverpaid.health.core.math

import dev.neverpaid.health.domain.model.Workout
import kotlinx.datetime.Instant
import kotlin.math.round

data class HistoricalSetRecord(
    val workoutId: String,
    val workoutName: String,
    val dateEpochMs: Long,
    val setNumber: Int,
    val setType: String,
    val weightKg: Double,
    val reps: Int,
    val e1rmKg: Double,
    val volumeKg: Double
)

data class AllTimeExercisePR(
    val best1RMKg: Double,
    val bestWeightKg: Double,
    val bestReps: Int,
    val totalSets: Int,
    val bestRecord: HistoricalSetRecord?,
    val bestWeightSetReps: Int = bestReps
)

object SetHistoryCalculator {

    private val aliasMap: Map<String, String> = run {
        val groups = listOf(
            listOf("barbellbenchpress", "benchpress", "flatbarbellbenchpress", "жимштангилёжа", "жимштангилежа", "жимлежа"),
            listOf("inclinebarbellbenchpress", "inclinebenchpress", "жимштангинанаклонной"),
            listOf("dumbbellbenchpress", "flatdumbbellbenchpress", "жимгантелейлёжа", "жимгантелейлежа"),
            listOf("inclinedumbbellpress", "inclinedumbbellbenchpress", "жимгантелейнанаклонной"),
            listOf("barbelldeadlift", "deadlift", "становая", "становаятяга", "становаятага", "становаяятяга"),
            listOf("romaniandeadlift", "barbellromaniandeadlift", "румынскаятяга"),
            listOf("barbellsquat", "squat", "backsquat", "приседаниясоштангой", "присед"),
            listOf("pullup", "weightedpullup", "pullups", "подтягивания"),
            listOf("dip", "dips", "weighteddip", "отжиманиянабрусьях", "брусья"),
            listOf("overheadpress", "barbellmilitarypress", "militarypress", "barbelloverheadpress", "армейскийжим"),
            listOf("cablelatpulldown", "latpulldown", "тягаверхнегоблока"),
            listOf("reverselatpulldown", "machinereverselatpulldown"),
            listOf("cableseatedrow", "seatedcablerow", "seatedrow", "тягагоризонтальногоблока"),
            listOf("facepull", "cableropefacepull", "тягиканатаклицу"),
            listOf("reversefly", "machinereversefly", "reardeltfly"),
            listOf("barbellbentoverrow", "barbellrow", "bentoverrow", "тягаштангивнаклоне"),
            listOf("dumbbelllateralraise", "lateralraise", "cableonearmlateralraise", "махивстороны"),
            listOf("barbellbicepcurl", "bicepcurl", "ezbarcurl", "подъемнабицепс"),
            listOf("dumbbellhammercurl", "dumbbellalternatinghammercurl", "hammercurl", "молотки"),
            listOf("tricepropepushdown", "cabletriceppushdown", "triceppushdown", "разгибаниянатрицепс")
        )
        buildMap {
            for (group in groups) {
                val canonical = group.first()
                for (alias in group) {
                    put(alias, canonical)
                }
            }
        }
    }

    fun normalizeExerciseName(name: String?): String {
        if (name == null) return ""
        return name
            .lowercase()
            .replace(Regex("""\s*\([^)]*\)"""), "")
            .replace(Regex("""[^a-z0-9а-яё]""", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    fun cleanStringAlphanumeric(name: String?): String {
        if (name == null) return ""
        return name
            .lowercase()
            .replace(Regex("""[^a-z0-9а-яё]""", RegexOption.IGNORE_CASE), "")
            .trim()
    }

    /**
     * Canonical exercise key so records & PRs persist seamlessly when switching programs.
     */
    fun canonicalExerciseKey(name: String?): String {
        val norm = normalizeExerciseName(name)
        if (norm.isEmpty()) return ""
        return aliasMap[norm] ?: norm
    }

    /**
     * Returns completed sets from the most recent finished workout matching this exercise.
     */
    fun latestWorkoutSets(allRecords: List<HistoricalSetRecord>): List<HistoricalSetRecord> {
        if (allRecords.isEmpty()) return emptyList()
        val sortedByDate = allRecords.sortedByDescending { it.dateEpochMs }
        val latestWorkoutId = sortedByDate.firstOrNull()?.workoutId ?: return emptyList()
        return sortedByDate.filter { it.workoutId == latestWorkoutId }.sortedBy { it.setNumber }
    }

    fun findPreviousRecordForSet(
        latestSets: List<HistoricalSetRecord>,
        setNumber: Int,
        setIndex: Int
    ): HistoricalSetRecord? {
        if (latestSets.isEmpty()) return null
        return latestSets.find { it.setNumber == setNumber }
            ?: latestSets.getOrNull(setIndex)
            ?: latestSets.lastOrNull()
    }

    fun extractExerciseHistory(
        workouts: List<Workout>,
        exerciseId: String?,
        exerciseName: String?
    ): List<HistoricalSetRecord> {
        val records = mutableListOf<HistoricalSetRecord>()
        val targetNorm = normalizeExerciseName(exerciseName)
        val targetCanonical = canonicalExerciseKey(exerciseName)

        for (w in workouts) {
            val finished = w.isFinished ||
                w.status.lowercase() in setOf("completed", "finished") ||
                !w.finishedAt.isNullOrBlank()
            if (!finished) continue
            val workoutEpochMs = if (w.startTimeEpochMs > 0L) {
                w.startTimeEpochMs
            } else {
                runCatching { Instant.parse(w.startedAt.trim()).toEpochMilliseconds() }.getOrDefault(0L)
            }

            for (ex in w.exercises) {
                val idMatch = exerciseId != null && ex.exerciseId == exerciseId
                val nameMatch = targetNorm.isNotEmpty() && normalizeExerciseName(ex.exerciseName) == targetNorm
                val canonicalMatch = targetCanonical.isNotEmpty() && canonicalExerciseKey(ex.exerciseName) == targetCanonical

                if (idMatch || nameMatch || canonicalMatch) {
                    for (s in ex.sets) {
                        if (!s.isCompleted || s.setType == "warmup") continue

                        val weight = s.weightKg
                        val reps = s.reps
                        if (weight <= 0.0 && reps <= 0) continue

                        val e1rm = StrengthCalculator.calculateE1RM(weight, reps) ?: weight
                        val volume = weight * reps

                        records.add(
                            HistoricalSetRecord(
                                workoutId = w.id,
                                workoutName = w.name.ifBlank { "Workout" },
                                dateEpochMs = workoutEpochMs,
                                setNumber = s.setNumber,
                                setType = s.setType,
                                weightKg = weight,
                                reps = reps,
                                e1rmKg = round(e1rm * 10.0) / 10.0,
                                volumeKg = round(volume * 10.0) / 10.0
                            )
                        )
                    }
                }
            }
        }

        return records
    }

    /**
     * Returns the 3 most recent sessions for a specific set number (sorted by recency descending).
     */
    fun getLast3RecentForSet(
        allRecords: List<HistoricalSetRecord>,
        setNumber: Int
    ): Pair<List<HistoricalSetRecord>, Boolean> {
        if (allRecords.isEmpty()) return Pair(emptyList(), false)

        val exact = allRecords.filter { it.setNumber == setNumber }
            .sortedByDescending { it.dateEpochMs }

        val result = mutableListOf<HistoricalSetRecord>()
        val seenKeys = mutableSetOf<String>()

        for (r in exact) {
            val key = "${r.workoutId}-${r.setNumber}"
            if (!seenKeys.contains(key)) {
                seenKeys.add(key)
                result.add(r)
                if (result.size >= 3) break
            }
        }

        // If fewer than 3, pull from other sets of this exercise
        if (result.size < 3) {
            val allSorted = allRecords.sortedByDescending { it.dateEpochMs }
            for (r in allSorted) {
                val key = "${r.workoutId}-${r.setNumber}"
                if (!seenKeys.contains(key)) {
                    seenKeys.add(key)
                    result.add(r)
                    if (result.size >= 3) break
                }
            }
        }

        return Pair(result, result.size > exact.size)
    }

    fun getTop3BestForSet(
        allRecords: List<HistoricalSetRecord>,
        setNumber: Int
    ): Pair<List<HistoricalSetRecord>, Boolean> {
        if (allRecords.isEmpty()) return Pair(emptyList(), false)

        val exact = allRecords.filter { it.setNumber == setNumber }

        val comparator = Comparator<HistoricalSetRecord> { a, b ->
            val scoreA = if (a.weightKg > 0) a.e1rmKg * 1000 + a.reps else a.reps.toDouble()
            val scoreB = if (b.weightKg > 0) b.e1rmKg * 1000 + b.reps else b.reps.toDouble()
            val diff = scoreB.compareTo(scoreA)
            if (diff != 0) return@Comparator diff
            if (b.weightKg != a.weightKg) return@Comparator b.weightKg.compareTo(a.weightKg)
            if (b.reps != a.reps) return@Comparator b.reps.compareTo(a.reps)
            b.dateEpochMs.compareTo(a.dateEpochMs)
        }

        val sortedExact = exact.sortedWith(comparator)
        val uniqueExact = mutableListOf<HistoricalSetRecord>()
        val seen = mutableSetOf<String>()

        for (r in sortedExact) {
            val key = "${r.workoutId}-${r.weightKg}-${r.reps}"
            if (!seen.contains(key)) {
                seen.add(key)
                uniqueExact.add(r)
                if (uniqueExact.size >= 3) break
            }
        }

        if (uniqueExact.isNotEmpty()) {
            return Pair(uniqueExact, false)
        }

        // Fallback to top records across all sets of this exercise
        val sortedAll = allRecords.sortedWith(comparator)
        val fallback = mutableListOf<HistoricalSetRecord>()
        val seenAll = mutableSetOf<String>()

        for (r in sortedAll) {
            val key = "${r.workoutId}-${r.weightKg}-${r.reps}"
            if (!seenAll.contains(key)) {
                seenAll.add(key)
                fallback.add(r)
                if (fallback.size >= 3) break
            }
        }

        return Pair(fallback, fallback.isNotEmpty())
    }

    fun getAllTimePR(records: List<HistoricalSetRecord>): AllTimeExercisePR {
        if (records.isEmpty()) return AllTimeExercisePR(0.0, 0.0, 0, 0, null, 0)

        var best1RM = 0.0
        var bestWeight = 0.0
        var bestWeightSetReps = 0
        var bestReps = 0
        var bestRecord: HistoricalSetRecord? = null
        var bestRepsRecord: HistoricalSetRecord? = null

        for (r in records) {
            if (r.e1rmKg > best1RM) {
                best1RM = r.e1rmKg
                bestRecord = r
            }
            if (r.weightKg > bestWeight || (r.weightKg == bestWeight && r.reps > bestWeightSetReps)) {
                bestWeight = r.weightKg
                bestWeightSetReps = r.reps
            }
            if (r.reps > bestReps) {
                bestReps = r.reps
                bestRepsRecord = r
            }
        }

        return AllTimeExercisePR(
            best1RMKg = best1RM,
            bestWeightKg = bestWeight,
            bestReps = bestReps,
            totalSets = records.size,
            bestRecord = bestRecord ?: bestRepsRecord,
            bestWeightSetReps = if (bestWeight > 0.0) bestWeightSetReps else bestReps
        )
    }

    fun formatPlateBreakdown(weightKg: Double): String? {
        if (weightKg < 20.0) return null
        if (weightKg == 20.0) return "(20кг)"
        val perSide = (weightKg - 20.0) / 2.0
        val perSideStr = if (perSide % 1.0 == 0.0) "${perSide.toInt()}" else "$perSide"
        return "(20+${perSideStr}кг)"
    }
}
