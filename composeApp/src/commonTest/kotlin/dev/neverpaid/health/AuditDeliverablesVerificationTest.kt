package dev.neverpaid.health

import dev.neverpaid.health.core.math.SetHistoryCalculator
import dev.neverpaid.health.data.repository.FakeNeverPaidRepository
import dev.neverpaid.health.domain.model.MealLog
import dev.neverpaid.health.domain.model.ReadinessAssessment
import dev.neverpaid.health.domain.model.Workout
import dev.neverpaid.health.domain.model.WorkoutExercise
import dev.neverpaid.health.domain.model.WorkoutSet
import dev.neverpaid.health.features.body.BodyUiAction
import dev.neverpaid.health.features.body.BodyViewModel
import dev.neverpaid.health.features.coach.CoachUiAction
import dev.neverpaid.health.features.coach.CoachViewModel
import dev.neverpaid.health.features.nutrition.NutritionUiAction
import dev.neverpaid.health.features.nutrition.NutritionViewModel
import dev.neverpaid.health.features.profile.ProfileUiAction
import dev.neverpaid.health.features.profile.ProfileViewModel
import dev.neverpaid.health.features.workout.WorkoutUiAction
import dev.neverpaid.health.features.workout.WorkoutViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.json.Json
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AuditDeliverablesVerificationTest {
    private val dispatcher = StandardTestDispatcher()
    private val json = Json { ignoreUnknownKeys = true }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun serverCompletedWorkoutHydratesIsFinishedAndEpochMsAndHistory() {
        val raw = """
            {
              "id": "srv-w1",
              "name": "Push Day",
              "status": "completed",
              "started_at": "2026-12-18T10:00:00Z",
              "finished_at": "2026-12-18T11:00:00Z",
              "exercises": [
                {
                  "instance_id": "inst-1",
                  "exercise_id": "ex-bench",
                  "exercise_name": "Barbell Bench Press",
                  "sets": [
                    {"id": "s1", "set_number": 1, "weight_kg": 100.0, "reps": 5, "completed": true},
                    {"id": "s2", "set_number": 1, "weight_kg": 80.0, "reps": 12, "completed": true}
                  ]
                }
              ]
            }
        """.trimIndent()
        val parsed = json.decodeFromString<Workout>(raw)
        assertTrue(parsed.isFinished, "Server completed workout must have isFinished=true")
        assertTrue(parsed.startTimeEpochMs > 0L, "Server ISO started_at must parse into startTimeEpochMs > 0")

        val records = SetHistoryCalculator.extractExerciseHistory(listOf(parsed), "ex-bench", "Barbell Bench Press")
        val pr = SetHistoryCalculator.getAllTimePR(records)
        assertEquals(100.0, pr.bestWeightKg)
        assertEquals(5, pr.bestWeightSetReps, "Must NOT cross-concatenate 100kg with 12 reps from another set!")

        val (top3, _) = SetHistoryCalculator.getTop3BestForSet(records, 1)
        assertEquals(2, top3.size)
    }

    @Test
    fun completingZeroKgPlaceholderPromotesPreviousWeightAndWarmupInsertsSets() = runTest {
        val repo = FakeNeverPaidRepository()
        val vm = WorkoutViewModel(repo)
        repo.startWorkoutWithExercises(
            title = "Bench Session",
            exercises = listOf(
                WorkoutExercise(
                    instanceId = "inst-bench",
                    exerciseId = "10000000-0000-0000-0000-000000000001",
                    exerciseName = "Barbell Bench Press",
                    sets = listOf(
                        WorkoutSet(
                            id = "set-1",
                            setNumber = 1,
                            weightKg = 0.0,
                            reps = 8,
                            previousWeightKg = 60.0,
                            previousReps = 8,
                            isCompleted = false
                        )
                    )
                )
            )
        )
        dispatcher.scheduler.advanceUntilIdle()

        vm.onAction(WorkoutUiAction.OnToggleSetComplete("inst-bench", "set-1"))
        dispatcher.scheduler.advanceUntilIdle()
        val completedSet = vm.state.value.workout!!.exercises.first().sets.first()
        assertTrue(completedSet.isCompleted)
        assertEquals(60.0, completedSet.weightKg, "Completing 0kg placeholder must promote previousWeightKg=60.0")

        vm.onAction(
            WorkoutUiAction.OnApplyWarmupSets(
                "inst-bench",
                listOf(30.0 to 8)
            )
        )
        dispatcher.scheduler.advanceUntilIdle()
        val allSets = vm.state.value.workout!!.exercises.first().sets
        assertEquals(2, allSets.size)
        assertEquals("warmup", allSets.first().setType)
        assertEquals(30.0, allSets.first().weightKg)
    }

    @Test
    fun profileToggleThemeAndLanguageNeverWipesSavedNutritionOrBodyGoals() = runTest {
        val repo = FakeNeverPaidRepository()
        val profileVm = ProfileViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        profileVm.onAction(ProfileUiAction.OnUpdateCalorieTarget("3100"))
        profileVm.onAction(ProfileUiAction.OnUpdateProteinTarget("210"))
        profileVm.onAction(ProfileUiAction.OnUpdateWaterGoal("3500"))
        profileVm.onAction(ProfileUiAction.OnSaveMacroTargets)
        dispatcher.scheduler.advanceUntilIdle()

        val bodyVm = BodyViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(0.0, bodyVm.state.value.latestWeightKg, "Fresh BodyScreen must not fake 80kg")
        assertNull(bodyVm.state.value.targetWeightKg, "Fresh BodyScreen must not fake 75kg target")
        bodyVm.onAction(BodyUiAction.OnSaveTargetWeight(82.5))
        dispatcher.scheduler.advanceUntilIdle()

        profileVm.onAction(ProfileUiAction.OnToggleDarkTheme(true))
        profileVm.onAction(ProfileUiAction.OnSelectLanguage("uz"))
        profileVm.onAction(ProfileUiAction.OnToggleUnits(false))
        dispatcher.scheduler.advanceUntilIdle()

        val prefs = repo.getUserPreferences().first()
        assertEquals(3100, prefs.calorieTarget)
        assertEquals(210, prefs.proteinTargetG)
        assertEquals(3500, prefs.waterGoalMl)
        assertEquals(82.5, prefs.targetWeightKg)
        assertEquals("uz", prefs.languageCode)
        assertTrue(prefs.darkTheme)
    }

    @Test
    fun nutritionAtomicEditPreservesDoubleFatsAndCoachReadinessUpdates() = runTest {
        val repo = FakeNeverPaidRepository()
        val nutVm = NutritionViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()

        val date = nutVm.state.value.selectedDate
        val initialMeal = MealLog(
            id = "meal-1",
            date = date,
            mealType = "lunch",
            name = "Salmon Bowl",
            calories = 520,
            proteinG = 38.5,
            fatG = 14.5,
            carbsG = 48.0
        )
        repo.addMealLog(initialMeal)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(14.5, nutVm.state.value.totalFats)

        nutVm.onAction(NutritionUiAction.OnStartEditMeal(initialMeal))
        nutVm.onAction(NutritionUiAction.OnMealFatsChanged("16,5"))
        nutVm.onAction(NutritionUiAction.OnSaveMeal)
        dispatcher.scheduler.advanceUntilIdle()

        val edited = nutVm.state.value.meals.single { it.id == "meal-1" }
        assertEquals(16.5, edited.fatsG)

        val coachVm = CoachViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(0, coachVm.state.value.insight.cnsScore, "Coach must not fake 88% readiness")

        val assessment = ReadinessAssessment(
            id = "r-1",
            date = date,
            sleepHours = 8.0,
            sleepQuality = 5,
            muscleSoreness = 1,
            cnsFatigue = 1,
            stressLevel = 1
        )
        coachVm.onAction(CoachUiAction.OnSubmitReadinessAssessment(assessment, ""))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(assessment.score, coachVm.state.value.insight.cnsScore)
    }
}
