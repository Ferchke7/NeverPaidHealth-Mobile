package dev.neverpaid.health.data.repository

import dev.neverpaid.health.core.math.SetHistoryCalculator
import dev.neverpaid.health.core.storage.DudaLocalStorage
import dev.neverpaid.health.domain.model.UserProfileDto
import dev.neverpaid.health.domain.model.Workout
import dev.neverpaid.health.domain.model.WorkoutExercise
import dev.neverpaid.health.domain.model.WorkoutSet
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NeverPaidRepositoryTest {

    private lateinit var repository: FakeNeverPaidRepository

    @BeforeTest
    fun setup() {
        repository = FakeNeverPaidRepository()
    }

    @Test
    fun testExerciseCatalogFiltering() = runTest {
        val chestBarbellExercises = repository.searchExercises(
            query = "Bench",
            muscle = "chest",
            equipment = "barbell"
        ).first()

        assertFalse(chestBarbellExercises.isEmpty())
        assertTrue(chestBarbellExercises.any { it.name.contains("Bench", ignoreCase = true) })
    }

    @Test
    fun testWorkoutLifecycle() = runTest {
        assertNull(repository.getActiveWorkout().first())

        val started = repository.startWorkout("Leg Day")
        assertNotNull(repository.getActiveWorkout().first())
        assertEquals("Leg Day", started.title)

        val finished = repository.finishActiveWorkout()
        assertNotNull(finished)
        assertTrue(finished!!.isFinished)
        assertNull(repository.getActiveWorkout().first())

        val history = repository.getWorkoutHistory().first()
        assertTrue(history.any { it.id == started.id })
    }

    @Test
    fun testCoachChat() = runTest {
        val reply = repository.sendCoachChatMessage("How is my bench press looking?")
        assertNotNull(reply)
        assertFalse(reply.isUser)
        assertTrue(reply.text.contains("Bench Press", ignoreCase = true))
    }

    @Test
    fun focusTimerAdvancesAcrossBackgroundPomodoroPhasesAndStopwatch() = runTest {
        var fakeNow = 5_000_000L
        val realRepo = NeverPaidRepositoryImpl(apiClient = null, nowProvider = { fakeNow })
        realRepo.discardFocusTimer()

        // Start 50m Pomodoro (2 x 25m work rounds separated by 5m short break)
        realRepo.startQuickFocusSession(
            title = "Deep Work",
            targetMinutes = 50,
            strategy = "25m",
            mode = "pomodoro"
        )
        var state = realRepo.getFocusTimerState().first()
        assertTrue(state.isActive)
        assertTrue(state.isRunning)
        assertEquals("work", state.pomodoroPhase)
        assertEquals(25 * 60, state.secondsRemaining)

        // App stays backgrounded for 10 minutes
        fakeNow += 10 * 60 * 1000L
        realRepo.syncFocusTimerFromClock()
        state = realRepo.getFocusTimerState().first()
        assertEquals("work", state.pomodoroPhase)
        assertEquals(15 * 60, state.secondsRemaining)
        assertEquals(10 * 60, state.secondsElapsedTotal)

        // Pause for 5 minutes -> remaining must not decrease
        realRepo.pauseFocusTimer()
        fakeNow += 5 * 60 * 1000L
        realRepo.syncFocusTimerFromClock()
        state = realRepo.getFocusTimerState().first()
        assertFalse(state.isRunning)
        assertEquals(15 * 60, state.secondsRemaining)

        // Resume and lock screen for 17 minutes (crosses remaining 15m work + 2m into short break)
        realRepo.resumeFocusTimer()
        fakeNow += 17 * 60 * 1000L
        realRepo.syncFocusTimerFromClock()
        state = realRepo.getFocusTimerState().first()
        assertTrue(state.isRunning)
        assertEquals("short_break", state.pomodoroPhase)
        assertEquals(3 * 60, state.secondsRemaining)
        assertEquals(25 * 60, state.secondsElapsedTotal)

        // Switch to stopwatch and jump 125 seconds
        realRepo.setFocusMode("stopwatch")
        realRepo.resumeFocusTimer()
        fakeNow += 125_000L
        realRepo.syncFocusTimerFromClock()
        state = realRepo.getFocusTimerState().first()
        assertEquals("stopwatch", state.mode)
        assertEquals(125, state.secondsElapsedTotal)

        realRepo.discardFocusTimer()
    }

    @Test
    fun focusAlarmPresetPersistsAndCompletesCleanly() = runTest {
        var fakeNow = 9_000_000L
        DudaLocalStorage.setFocusAlarmPreset("radar")
        val realRepo = NeverPaidRepositoryImpl(apiClient = null, nowProvider = { fakeNow })
        realRepo.discardFocusTimer()

        realRepo.setFocusAlarmPreset("bell")
        assertEquals("bell", DudaLocalStorage.getFocusAlarmPreset())
        assertEquals("bell", realRepo.getFocusTimerState().first().alarmPreset)

        val freshRepo = NeverPaidRepositoryImpl(apiClient = null, nowProvider = { fakeNow })
        assertEquals("bell", freshRepo.getFocusTimerState().first().alarmPreset)

        freshRepo.startQuickFocusSession(
            title = "WAP Check",
            targetMinutes = 1,
            strategy = "single",
            mode = "target_timer"
        )
        assertEquals("bell", freshRepo.getFocusTimerState().first().alarmPreset)

        fakeNow += 60_000L
        freshRepo.syncFocusTimerFromClock()
        val doneState = freshRepo.getFocusTimerState().first()
        assertFalse(doneState.isRunning)
        assertEquals(0, doneState.secondsRemaining)
        assertEquals(60, doneState.secondsElapsedTotal)

        freshRepo.stopFocusAlarm()
        freshRepo.discardFocusTimer()
        DudaLocalStorage.setFocusAlarmPreset("radar")
    }

    @Test
    fun normalizeRemoteActiveWorkoutPreservesMetadataInstanceIdsNotesAndPreviousSets() = runTest {
        val realRepo = NeverPaidRepositoryImpl(apiClient = null)
        val existing = Workout(
            id = "w-active-1",
            routineId = "r-1",
            programId = "p-1",
            programDayNumber = 2,
            name = "Pull 2",
            notes = "Focus on scapular retraction",
            status = "in_progress",
            startedAt = "2026-12-27T02:00:00Z",
            startTimeEpochMs = 1_798_336_800_000L,
            exercises = listOf(
                WorkoutExercise(
                    instanceId = "inst-face-pull",
                    exerciseId = "20000000-0000-0000-0000-000000000009",
                    exerciseName = "Cable Rope Face Pull",
                    measurementType = "weight_reps",
                    primaryMuscleGroup = "shoulders",
                    equipment = "cable",
                    orderIndex = 0,
                    notes = "Rope to forehead",
                    sets = listOf(
                        WorkoutSet(
                            id = "set-1",
                            setNumber = 1,
                            weightKg = 30.0,
                            reps = 15,
                            previousWeightKg = 35.0,
                            previousReps = 15,
                            isCompleted = true
                        )
                    )
                )
            )
        )
        val remoteWithoutClientFields = Workout(
            id = "w-active-1",
            routineId = null,
            programId = null,
            programDayNumber = null,
            name = "Pull 2",
            notes = "",
            status = "in_progress",
            startedAt = "2026-12-27T02:00:00Z",
            startTimeEpochMs = 0L,
            exercises = listOf(
                WorkoutExercise(
                    instanceId = "",
                    exerciseId = "20000000-0000-0000-0000-000000000009",
                    exerciseName = "Cable Rope Face Pull",
                    measurementType = "weight_reps",
                    primaryMuscleGroup = "",
                    equipment = "",
                    orderIndex = 0,
                    notes = "",
                    sets = listOf(
                        WorkoutSet(
                            id = "set-1",
                            setNumber = 1,
                            weightKg = 30.0,
                            reps = 15,
                            previousWeightKg = null,
                            previousReps = null,
                            isCompleted = true
                        )
                    )
                )
            )
        )

        val merged = realRepo.normalizeRemoteActiveWorkout(remoteWithoutClientFields, existing)
        assertEquals("r-1", merged.routineId)
        assertEquals("p-1", merged.programId)
        assertEquals(2, merged.programDayNumber)
        assertEquals("Focus on scapular retraction", merged.notes)

        val ex = merged.exercises.single()
        assertEquals("inst-face-pull", ex.instanceId)
        assertEquals("shoulders", ex.primaryMuscleGroup)
        assertEquals("cable", ex.equipment)
        assertEquals("Rope to forehead", ex.notes)

        val s = ex.sets.single()
        assertEquals(35.0, s.previousWeightKg)
        assertEquals(15, s.previousReps)
    }

    @Test
    fun canonicalExerciseAliasesMatchSeedMismatchesAndRussianNames() {
        assertEquals(
            SetHistoryCalculator.canonicalExerciseKey("Cable Rope Face Pull"),
            SetHistoryCalculator.canonicalExerciseKey("Face Pull")
        )
        assertEquals(
            SetHistoryCalculator.canonicalExerciseKey("Machine Reverse Lat Pulldown"),
            SetHistoryCalculator.canonicalExerciseKey("Reverse Lat Pulldown (Neutral)")
        )
        assertEquals(
            SetHistoryCalculator.canonicalExerciseKey("Становая тяга"),
            SetHistoryCalculator.canonicalExerciseKey("Barbell Deadlift")
        )
    }

    @Test
    fun userProfileDtoDecodesBackendTargetFields() {
        val json = Json { ignoreUnknownKeys = true }
        val decoded = json.decodeFromString<UserProfileDto>(
            """
            {
              "id": "u-1",
              "email": "test@duda.uz",
              "display_name": "Fer",
              "age": 26,
              "calorie_target": 2800,
              "protein_target_g": 185.5,
              "carbs_target_g": 310.0,
              "fat_target_g": 80.0,
              "water_goal_ml": 3200,
              "bar_weight_kg": 15.0
            }
            """.trimIndent()
        )
        assertEquals(26, decoded.age)
        assertEquals(2800, decoded.calorieTarget)
        assertEquals(185.5, decoded.proteinTargetG)
        assertEquals(310.0, decoded.carbsTargetG)
        assertEquals(80.0, decoded.fatTargetG)
        assertEquals(3200, decoded.waterGoalMl)
        assertEquals(15.0, decoded.barWeightKg)
    }
}
