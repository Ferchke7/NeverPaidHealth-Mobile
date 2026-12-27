package dev.neverpaid.health.features.workout

import androidx.lifecycle.viewModelScope
import dev.neverpaid.health.core.audio.AthleteSoundManager
import dev.neverpaid.health.core.i18n.getDudaStrings
import dev.neverpaid.health.core.math.SetHistoryCalculator
import dev.neverpaid.health.core.math.SimpleWorkoutMath
import dev.neverpaid.health.core.mvi.BaseViewModel
import dev.neverpaid.health.core.platform.LiveWorkoutWidgetState
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.core.platform.TimerNotificationIds
import dev.neverpaid.health.core.storage.DudaLocalStorage
import dev.neverpaid.health.domain.model.Exercise
import dev.neverpaid.health.domain.model.PersistedRestTimerState
import dev.neverpaid.health.domain.model.Workout
import dev.neverpaid.health.domain.model.WorkoutExercise
import dev.neverpaid.health.domain.model.WorkoutSet
import dev.neverpaid.health.domain.repository.NeverPaidRepository
import dev.neverpaid.health.domain.repository.UserPreferencesData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.ceil

class WorkoutViewModel(
    private val repository: NeverPaidRepository,
    private val nowProvider: () -> Long = { PlatformBridge.currentTimeMillis() }
) : BaseViewModel<WorkoutUiAction, WorkoutUiState, WorkoutUiEffect>(
    initialState = WorkoutUiState()
) {

    private var restTimerJob: Job? = null
    private var restTimerEndEpochMs: Long = 0L
    private var restTimerTotalSeconds: Int = 90
    private var restTimerVirtualRemaining: Int = 0
    private var lastForegroundRestAlertEndMs: Long = 0L
    private var restoredRestWorkoutId: String? = null
    private var defaultRestSeconds = 90

    init {
        observeWorkoutAndCatalog()
        PlatformBridge.setRestTimerExternalListener {
            viewModelScope.launch {
                syncRestTimerFromClock()
            }
        }
    }

    override fun onAction(action: WorkoutUiAction) {
        when (action) {
            is WorkoutUiAction.OnUpdateWorkoutTitle -> updateWorkoutTitle(action.title)
            is WorkoutUiAction.OnUpdateWorkoutNotes -> updateWorkoutNotes(action.notes)
            is WorkoutUiAction.OnUpdateWeight -> updateWeight(action.exerciseId, action.setId, action.weight)
            is WorkoutUiAction.OnUpdateReps -> updateReps(action.exerciseId, action.setId, action.reps)
            is WorkoutUiAction.OnUpdateDurationSeconds -> updateDurationSeconds(action.exerciseId, action.setId, action.seconds)
            is WorkoutUiAction.OnApplyWarmupSets -> applyWarmupSets(action.exerciseId, action.warmupSets)
            is WorkoutUiAction.OnApplyPreviousSet -> applyPreviousSet(action.exerciseId, action.setId)
            is WorkoutUiAction.OnApplySetValues -> {
                updateWeight(action.exerciseId, action.setId, action.weightKg)
                updateReps(action.exerciseId, action.setId, action.reps)
                sendEffect(WorkoutUiEffect.TriggerHaptic)
            }
            is WorkoutUiAction.OnOpenSetHistorySheet -> {
                updateState {
                    copy(
                        historySheetExerciseId = action.exerciseId,
                        historySheetExerciseName = action.exerciseName,
                        historySheetSetNumber = action.setNumber,
                        historySheetActiveSetId = action.setId
                    )
                }
            }
            WorkoutUiAction.OnCloseSetHistorySheet -> {
                updateState {
                    copy(
                        historySheetExerciseId = null,
                        historySheetExerciseName = null,
                        historySheetSetNumber = null,
                        historySheetActiveSetId = null
                    )
                }
            }
            is WorkoutUiAction.OnToggleSetComplete -> toggleSetComplete(action.exerciseId, action.setId)
            is WorkoutUiAction.OnToggleSetType -> cycleSetType(action.exerciseId, action.setId)
            is WorkoutUiAction.OnAddSet -> addSetToExercise(action.exerciseId)
            is WorkoutUiAction.OnDeleteSet -> deleteSet(action.exerciseId, action.setId)
            is WorkoutUiAction.OnUpdateExerciseNotes -> updateExerciseNotes(action.exerciseId, action.notes)
            WorkoutUiAction.OnOpenExercisePicker -> {
                updateState { copy(showExercisePicker = true, swappingExerciseId = null) }
            }
            is WorkoutUiAction.OnOpenSwapExercisePicker -> {
                updateState { copy(showExercisePicker = true, swappingExerciseId = action.exerciseIdToSwap) }
            }
            WorkoutUiAction.OnCloseExercisePicker -> {
                updateState { copy(showExercisePicker = false, swappingExerciseId = null) }
            }
            is WorkoutUiAction.OnSelectExerciseToAdd -> addOrSwapExercise(action.exercise)
            is WorkoutUiAction.OnInspectExercise -> {
                updateState { copy(inspectedExercise = action.exercise) }
            }
            is WorkoutUiAction.OnRemoveExercise -> removeExerciseFromWorkout(action.exerciseId)
            WorkoutUiAction.OnFinishWorkoutClick -> finishWorkout()
            WorkoutUiAction.OnDiscardWorkoutClick -> discardWorkout()
            is WorkoutUiAction.OnRestTimerAddSeconds -> addSecondsToRestTimer(action.seconds)
            is WorkoutUiAction.OnStartManualRestTimer -> startRestTimer(action.seconds)
            WorkoutUiAction.OnRestTimerSkip -> stopRestTimer()
            WorkoutUiAction.OnSyncRestTimer -> syncRestTimerFromClock()
        }
    }

    private fun observeWorkoutAndCatalog() {
        launchGuarded(onError = { err -> sendError(err) }) {
            repository.getPreviousNotesMap().collect { notesMap ->
                updateState { copy(previousNotesMap = notesMap) }
            }
        }
        launchGuarded(onError = { err -> sendError(err) }) {
            combine(
                repository.getActiveWorkout(),
                repository.getExercises(),
                repository.getUserPreferences(),
                repository.getWorkoutHistory()
            ) { active, exercises, prefs, history ->
                WorkoutInitData(active, exercises, prefs, history)
            }.collect { (active, exercises, prefs, history) ->
                defaultRestSeconds = prefs.defaultRestSeconds
                updateState {
                    copy(
                        workout = active,
                        workoutStartTimeEpochMs = active?.startTimeEpochMs ?: nowProvider(),
                        availableExercises = exercises,
                        isKgUnit = prefs.useKilograms,
                        workoutHistory = history
                    )
                }
                if (active != null && restoredRestWorkoutId != active.id) {
                    restoredRestWorkoutId = active.id
                    restoreRestTimerIfNeeded(active.id)
                }
            }
        }
    }

    private fun updateWorkoutTitle(title: String) {
        val currentWorkout = currentState.workout ?: return
        val updated = currentWorkout.copy(name = title)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun updateWorkoutNotes(notes: String) {
        val currentWorkout = currentState.workout ?: return
        val updated = currentWorkout.copy(notes = notes)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun matchesExerciseTarget(exercises: List<WorkoutExercise>, ex: WorkoutExercise, targetId: String): Boolean {
        val hasInstanceMatch = exercises.any { it.instanceId == targetId || it.id == targetId }
        return if (hasInstanceMatch) {
            ex.instanceId == targetId || ex.id == targetId
        } else {
            ex.exerciseId == targetId
        }
    }

    private fun updateWeight(exerciseId: String, setId: String, weight: Double) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                ex.copy(sets = ex.sets.map { s ->
                    if (s.id == setId) s.copy(weightKg = weight.coerceAtLeast(0.0)) else s
                })
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun updateReps(exerciseId: String, setId: String, reps: Int) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                val isDur = SimpleWorkoutMath.isDurationOnlyExercise(ex.exerciseName, ex.measurementType)
                ex.copy(sets = ex.sets.map { s ->
                    if (s.id == setId) {
                        val safe = reps.coerceAtLeast(0)
                        s.copy(
                            reps = safe,
                            durationSeconds = if (isDur) safe else s.durationSeconds
                        )
                    } else s
                })
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun updateDurationSeconds(exerciseId: String, setId: String, seconds: Int) {
        val currentWorkout = currentState.workout ?: return
        val safe = seconds.coerceAtLeast(0)
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                ex.copy(sets = ex.sets.map { s ->
                    if (s.id == setId) s.copy(durationSeconds = safe, reps = safe) else s
                })
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun applyWarmupSets(exerciseId: String, warmupSets: List<Pair<Double, Int>>) {
        if (warmupSets.isEmpty()) return
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                val keptSets = ex.sets.filterNot { it.setType == "warmup" && !it.isCompleted }
                val newWarmups = warmupSets.mapIndexed { idx, (wKg, reps) ->
                    WorkoutSet(
                        id = PlatformBridge.generateUuid(),
                        setNumber = idx + 1,
                        setType = "warmup",
                        weightKg = wKg.coerceAtLeast(0.0),
                        reps = reps.coerceAtLeast(1),
                        isCompleted = false
                    )
                }
                val combined = (newWarmups + keptSets).mapIndexed { index, s ->
                    s.copy(setNumber = index + 1)
                }
                ex.copy(sets = combined)
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
        sendEffect(WorkoutUiEffect.TriggerHaptic)
    }

    private fun applyPreviousSet(exerciseId: String, setId: String) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                val latestHistorySets = SetHistoryCalculator.latestWorkoutSets(
                    SetHistoryCalculator.extractExerciseHistory(currentState.workoutHistory, ex.exerciseId, ex.exerciseName)
                )
                ex.copy(sets = ex.sets.mapIndexed { idx, s ->
                    if (s.id == setId) {
                        val fallback = SetHistoryCalculator.findPreviousRecordForSet(latestHistorySets, s.setNumber, idx)
                        val prevW = s.previousWeightKg ?: fallback?.weightKg
                        val prevR = s.previousReps ?: fallback?.reps
                        if (prevW != null && prevR != null) {
                            s.copy(
                                weightKg = prevW,
                                reps = prevR,
                                previousWeightKg = prevW,
                                previousReps = prevR
                            )
                        } else s
                    } else s
                })
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
        sendEffect(WorkoutUiEffect.TriggerHaptic)
    }

    private fun updateExerciseNotes(exerciseId: String, notes: String) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) ex.copy(notes = notes) else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun toggleSetComplete(exerciseId: String, setId: String) {
        val currentWorkout = currentState.workout ?: return
        var becomesCompleted = false

        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                val isDur = SimpleWorkoutMath.isDurationOnlyExercise(ex.exerciseName, ex.measurementType)
                val isBw = SimpleWorkoutMath.isBodyweightExercise(ex.equipment, ex.measurementType)
                ex.copy(sets = ex.sets.map { s ->
                    if (s.id == setId) {
                        val newCompleted = !s.isCompleted
                        becomesCompleted = newCompleted
                        if (newCompleted) {
                            val promotedWeight = if (!isDur && !isBw && s.weightKg == 0.0 && (s.previousWeightKg ?: 0.0) > 0.0) {
                                s.previousWeightKg!!
                            } else {
                                s.weightKg
                            }
                            val promotedReps = if (s.reps == 0 && (s.previousReps ?: 0) > 0) {
                                s.previousReps!!
                            } else {
                                s.reps
                            }
                            s.copy(
                                weightKg = promotedWeight,
                                reps = promotedReps,
                                isCompleted = true
                            )
                        } else {
                            s.copy(isCompleted = false)
                        }
                    } else s
                })
            } else ex
        }

        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)

        if (becomesCompleted) {
            PlatformBridge.stopAlertVibration()
            sendEffect(WorkoutUiEffect.TriggerHaptic)
            startRestTimer(defaultRestSeconds)
        }
    }

    private fun cycleSetType(exerciseId: String, setId: String) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                ex.copy(sets = ex.sets.map { s ->
                    if (s.id == setId) {
                        val nextType = when (s.type) {
                            "normal" -> "warmup"
                            "warmup" -> "drop"
                            "drop" -> "failure"
                            else -> "normal"
                        }
                        s.copy(setType = nextType)
                    } else s
                })
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun addSetToExercise(exerciseId: String) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                val lastSet = ex.sets.lastOrNull()
                val nextSetNumber = ex.sets.size + 1
                val isDur = SimpleWorkoutMath.isDurationOnlyExercise(ex.exerciseName, ex.measurementType)
                val newSet = WorkoutSet(
                    id = PlatformBridge.generateUuid(),
                    setNumber = nextSetNumber,
                    weightKg = lastSet?.weightKg ?: 0.0,
                    reps = lastSet?.reps ?: if (isDur) 60 else 10,
                    durationSeconds = if (isDur) (lastSet?.durationSeconds ?: lastSet?.reps ?: 60) else null,
                    setType = "normal",
                    isCompleted = false,
                    previousWeightKg = lastSet?.previousWeightKg ?: lastSet?.weightKg?.takeIf { it > 0.0 },
                    previousReps = lastSet?.previousReps ?: lastSet?.reps?.takeIf { it > 0 }
                )
                ex.copy(sets = ex.sets + newSet)
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun deleteSet(exerciseId: String, setId: String) {
        val currentWorkout = currentState.workout ?: return
        val updatedExercises = currentWorkout.exercises.map { ex ->
            if (matchesExerciseTarget(currentWorkout.exercises, ex, exerciseId)) {
                val filtered = ex.sets.filter { it.id != setId }
                val renumbered = filtered.mapIndexed { index, s -> s.copy(setNumber = index + 1) }
                ex.copy(sets = renumbered)
            } else ex
        }
        val updated = currentWorkout.copy(exercises = updatedExercises)
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun addOrSwapExercise(exercise: Exercise) {
        val currentWorkout = currentState.workout ?: return
        val swappingId = currentState.swappingExerciseId
        val isDur = SimpleWorkoutMath.isDurationOnlyExercise(exercise.name, exercise.measurementType)

        val newExercise = WorkoutExercise(
            instanceId = PlatformBridge.generateUuid(),
            exerciseId = exercise.id,
            exerciseName = exercise.name,
            measurementType = exercise.measurementType,
            primaryMuscleGroup = exercise.effectiveMuscle,
            equipment = exercise.equipment,
            orderIndex = currentWorkout.exercises.size + 1,
            sets = listOf(
                WorkoutSet(
                    id = PlatformBridge.generateUuid(),
                    setNumber = 1,
                    weightKg = 0.0,
                    reps = if (isDur) 60 else 10,
                    durationSeconds = if (isDur) 60 else null,
                    setType = "normal",
                    isCompleted = false
                )
            )
        )

        val updatedList = if (swappingId != null) {
            currentWorkout.exercises.map { existing ->
                if (matchesExerciseTarget(currentWorkout.exercises, existing, swappingId)) {
                    newExercise.copy(
                        orderIndex = existing.orderIndex,
                        sets = existing.sets.mapIndexed { index, set ->
                            WorkoutSet(
                                id = PlatformBridge.generateUuid(),
                                setNumber = index + 1,
                                setType = set.setType,
                                weightKg = 0.0,
                                reps = if (isDur) 60 else 10,
                                durationSeconds = if (isDur) 60 else null,
                                isCompleted = false
                            )
                        }.ifEmpty { newExercise.sets }
                    )
                } else existing
            }
        } else {
            currentWorkout.exercises + newExercise
        }

        val updated = currentWorkout.copy(exercises = updatedList)
        updateState { copy(workout = updated, showExercisePicker = false, swappingExerciseId = null) }
        repository.updateActiveWorkout(updated)

        // Fetch previous performance for this exercise from cache or local workout history
        launchGuarded(onError = { err -> sendError(err) }) {
            val prevMap = repository.getPreviousPerformance(listOf(exercise.id))
            val canon = SetHistoryCalculator.canonicalExerciseKey(exercise.name)
            val prevSets = prevMap[exercise.id].orEmpty().ifEmpty {
                prevMap.entries.firstOrNull { (k, v) ->
                    v.isNotEmpty() && canon.isNotEmpty() && SetHistoryCalculator.canonicalExerciseKey(k) == canon
                }?.value.orEmpty()
            }
            val latestHistorySets = SetHistoryCalculator.latestWorkoutSets(
                SetHistoryCalculator.extractExerciseHistory(currentState.workoutHistory, exercise.id, exercise.name)
            )
            if (prevSets.isNotEmpty() || latestHistorySets.isNotEmpty()) {
                val latestWorkout = currentState.workout ?: return@launchGuarded
                if (latestWorkout.id != currentWorkout.id) return@launchGuarded
                val enriched = latestWorkout.copy(
                    exercises = latestWorkout.exercises.map { ex ->
                        if (ex.instanceId == newExercise.instanceId) {
                            ex.copy(
                                sets = ex.sets.mapIndexed { idx, s ->
                                    val prev = prevSets.find { it.setNumber == idx + 1 }
                                        ?: prevSets.getOrNull(idx)
                                        ?: prevSets.lastOrNull()
                                    val histPrev = SetHistoryCalculator.findPreviousRecordForSet(latestHistorySets, s.setNumber, idx)
                                    val resolvedW = prev?.weightKg ?: histPrev?.weightKg
                                    val resolvedR = prev?.reps ?: histPrev?.reps
                                    if (resolvedW != null && resolvedR != null) {
                                        s.copy(
                                            previousWeightKg = resolvedW,
                                            previousReps = resolvedR
                                        )
                                    } else s
                                }
                            )
                        } else ex
                    }
                )
                updateState { copy(workout = enriched) }
                repository.updateActiveWorkout(enriched)
            }
        }
    }

    private fun removeExerciseFromWorkout(exerciseId: String) {
        val currentWorkout = currentState.workout ?: return
        val updated = currentWorkout.copy(
            exercises = currentWorkout.exercises.filterNot {
                matchesExerciseTarget(currentWorkout.exercises, it, exerciseId)
            }
        )
        updateState { copy(workout = updated) }
        repository.updateActiveWorkout(updated)
    }

    private fun finishWorkout() {
        val finished = repository.finishActiveWorkout()
        stopRestTimer()
        if (finished != null) {
            sendEffect(WorkoutUiEffect.NavigateBack)
        } else {
            sendEffect(WorkoutUiEffect.NavigateBack)
        }
    }

    private fun discardWorkout() {
        repository.discardActiveWorkout()
        stopRestTimer()
        sendEffect(WorkoutUiEffect.NavigateBack)
    }

    private fun currentStrings() = getDudaStrings(DudaLocalStorage.getUserPreferences().languageCode)

    private fun publishRestToWidget(endMs: Long, totalSec: Int) {
        val workout = currentState.workout ?: return
        val allSets = workout.exercises.flatMap { it.sets }
        val currentEx = workout.exercises.firstOrNull { ex -> ex.sets.any { !it.isCompleted } }
            ?: workout.exercises.lastOrNull()
        val prefs = DudaLocalStorage.getUserPreferences()
        PlatformBridge.updateLiveWorkoutWidget(
            LiveWorkoutWidgetState(
                workoutId = workout.id,
                workoutTitle = workout.title,
                startTimeEpochMs = workout.startTimeEpochMs.takeIf { it > 0L } ?: nowProvider(),
                completedSets = allSets.count { it.isCompleted },
                totalSets = allSets.size,
                totalVolumeKg = workout.totalVolume,
                currentExerciseName = currentEx?.exerciseName.orEmpty(),
                restEndEpochMs = endMs,
                restTotalSeconds = totalSec,
                defaultRestSeconds = defaultRestSeconds,
                useKilograms = currentState.isKgUnit,
                languageCode = prefs.languageCode
            )
        )
    }

    private fun scheduleRestAlarm(endMs: Long) {
        val strings = currentStrings()
        PlatformBridge.requestNotificationPermission()
        PlatformBridge.scheduleTimerNotification(
            timerId = TimerNotificationIds.REST,
            triggerAtEpochMs = endMs,
            title = strings.restNotificationTitle,
            body = strings.workoutRestUp,
            showOngoingCountdown = true,
            ongoingTitle = strings.restOngoingTitle,
            ongoingBody = currentState.workout?.title.orEmpty()
        )
    }

    private fun restoreRestTimerIfNeeded(workoutId: String) {
        if (restTimerEndEpochMs > 0L) return
        val saved = DudaLocalStorage.getRestTimerState() ?: return
        if (saved.workoutId.isNotBlank() && saved.workoutId != workoutId) return
        val now = nowProvider()
        val remaining = ceil((saved.endEpochMs - now) / 1000.0).toInt().coerceAtLeast(0)
        if (remaining <= 0) {
            DudaLocalStorage.setRestTimerState(null)
            PlatformBridge.cancelTimerNotification(TimerNotificationIds.REST)
            return
        }
        restTimerEndEpochMs = saved.endEpochMs
        restTimerTotalSeconds = saved.totalSeconds.coerceAtLeast(remaining)
        restTimerVirtualRemaining = remaining
        updateState {
            copy(
                restTimerSecondsRemaining = remaining,
                restTimerTotalSeconds = restTimerTotalSeconds,
                restTimerEndEpochMs = restTimerEndEpochMs,
                isRestTimerActive = true
            )
        }
        launchRestTickerLoop()
    }

    private fun startRestTimer(seconds: Int) {
        PlatformBridge.stopAlertVibration()
        restTimerJob?.cancel()
        val safeSec = seconds.coerceAtLeast(1)
        val now = nowProvider()
        val endMs = now + safeSec * 1000L
        restTimerEndEpochMs = endMs
        restTimerTotalSeconds = safeSec
        restTimerVirtualRemaining = safeSec
        DudaLocalStorage.setRestTimerState(
            PersistedRestTimerState(
                workoutId = currentState.workout?.id.orEmpty(),
                endEpochMs = endMs,
                totalSeconds = safeSec
            )
        )
        publishRestToWidget(endMs, safeSec)
        scheduleRestAlarm(endMs)
        updateState {
            copy(
                restTimerSecondsRemaining = safeSec,
                restTimerTotalSeconds = safeSec,
                restTimerEndEpochMs = endMs,
                isRestTimerActive = true
            )
        }
        launchRestTickerLoop()
    }

    private fun launchRestTickerLoop() {
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            while (isActive && restTimerEndEpochMs > 0L && currentState.isRestTimerActive) {
                delay(1000L)
                if (restTimerEndEpochMs <= 0L || !currentState.isRestTimerActive) break
                val now = nowProvider()
                val wallRemaining = ceil((restTimerEndEpochMs - now) / 1000.0).toInt().coerceAtLeast(0)
                restTimerVirtualRemaining = (restTimerVirtualRemaining - 1).coerceAtLeast(0)
                val remaining = minOf(restTimerVirtualRemaining, wallRemaining)
                restTimerVirtualRemaining = remaining
                if (remaining <= 0) {
                    val expiredLongAgo = wallRemaining <= 0 && (now - restTimerEndEpochMs) > 2500L
                    completeRestTimer(expiredInBackground = expiredLongAgo)
                    break
                } else {
                    if (remaining in 1..3) {
                        AthleteSoundManager.playRestCountdown(remaining)
                    }
                    updateState {
                        copy(
                            restTimerSecondsRemaining = remaining,
                            isRestTimerActive = true
                        )
                    }
                }
            }
        }
    }

    private fun clearLocalRestTimerUi() {
        restTimerJob?.cancel()
        restTimerJob = null
        restTimerEndEpochMs = 0L
        restTimerVirtualRemaining = 0
        publishRestToWidget(0L, 0)
        updateState {
            copy(
                restTimerSecondsRemaining = 0,
                restTimerEndEpochMs = 0L,
                isRestTimerActive = false
            )
        }
    }

    fun syncRestTimerFromClock() {
        val now = nowProvider()
        val saved = DudaLocalStorage.getRestTimerState()
        val activeWorkoutId = currentState.workout?.id
        val validSaved = saved?.takeIf {
            activeWorkoutId.isNullOrBlank() || it.workoutId.isBlank() || it.workoutId == activeWorkoutId
        }
        if (validSaved == null) {
            if (restTimerEndEpochMs > 0L || currentState.isRestTimerActive) {
                clearLocalRestTimerUi()
            }
            return
        }
        val endMs = validSaved.endEpochMs
        val totalSec = validSaved.totalSeconds.coerceAtLeast(1)
        val remaining = ceil((endMs - now) / 1000.0).toInt().coerceAtLeast(0)
        if (remaining <= 0) {
            restTimerEndEpochMs = endMs
            restTimerTotalSeconds = totalSec
            completeRestTimer(expiredInBackground = (now - endMs) > 2500L)
        } else {
            restTimerEndEpochMs = endMs
            restTimerTotalSeconds = totalSec
            restTimerVirtualRemaining = remaining
            updateState {
                copy(
                    restTimerSecondsRemaining = remaining,
                    restTimerTotalSeconds = totalSec,
                    restTimerEndEpochMs = endMs,
                    isRestTimerActive = true
                )
            }
            if (restTimerJob == null || restTimerJob?.isActive != true) {
                launchRestTickerLoop()
            }
        }
    }

    private fun completeRestTimer(expiredInBackground: Boolean) {
        val finishedEndMs = restTimerEndEpochMs
        restTimerJob?.cancel()
        restTimerJob = null
        restTimerEndEpochMs = 0L
        restTimerVirtualRemaining = 0
        DudaLocalStorage.setRestTimerState(null)
        if (!expiredInBackground) {
            PlatformBridge.cancelTimerNotification(TimerNotificationIds.REST)
        }
        publishRestToWidget(0L, 0)
        updateState {
            copy(
                restTimerSecondsRemaining = 0,
                restTimerEndEpochMs = 0L,
                isRestTimerActive = false
            )
        }
        if (!expiredInBackground && finishedEndMs > 0L && finishedEndMs != lastForegroundRestAlertEndMs) {
            lastForegroundRestAlertEndMs = finishedEndMs
            val strings = currentStrings()
            if (!PlatformBridge.isAppInForeground()) {
                PlatformBridge.showTimerAlertNotification(
                    timerId = TimerNotificationIds.REST,
                    title = strings.restNotificationTitle,
                    body = strings.workoutRestUp
                )
            }
            AthleteSoundManager.playRestCountdown(0)
            if (PlatformBridge.isAppInForeground()) {
                sendEffect(WorkoutUiEffect.ShowToast(strings.workoutRestUp))
            }
        }
    }

    private fun addSecondsToRestTimer(seconds: Int) {
        val now = nowProvider()
        val baseEnd = if (restTimerEndEpochMs > now) restTimerEndEpochMs else (now + currentState.restTimerSecondsRemaining * 1000L)
        val newEnd = baseEnd + seconds * 1000L
        val wallUpdated = ceil((newEnd - now) / 1000.0).toInt().coerceAtLeast(0)
        val virtualUpdated = (restTimerVirtualRemaining + seconds).coerceAtLeast(0)
        val updated = minOf(wallUpdated, virtualUpdated)
        if (updated <= 0 || newEnd <= now) {
            stopRestTimer()
            return
        }
        val newTotal = maxOf(restTimerTotalSeconds, updated)
        restTimerEndEpochMs = newEnd
        restTimerTotalSeconds = newTotal
        restTimerVirtualRemaining = updated
        DudaLocalStorage.setRestTimerState(
            PersistedRestTimerState(
                workoutId = currentState.workout?.id.orEmpty(),
                endEpochMs = newEnd,
                totalSeconds = newTotal
            )
        )
        publishRestToWidget(newEnd, newTotal)
        scheduleRestAlarm(newEnd)
        updateState {
            copy(
                restTimerSecondsRemaining = updated,
                restTimerTotalSeconds = newTotal,
                restTimerEndEpochMs = newEnd,
                isRestTimerActive = true
            )
        }
        if (restTimerJob == null || restTimerJob?.isActive != true) {
            launchRestTickerLoop()
        }
    }

    private fun stopRestTimer() {
        PlatformBridge.stopAlertVibration()
        restTimerJob?.cancel()
        restTimerJob = null
        restTimerEndEpochMs = 0L
        restTimerVirtualRemaining = 0
        DudaLocalStorage.setRestTimerState(null)
        PlatformBridge.cancelTimerNotification(TimerNotificationIds.REST)
        publishRestToWidget(0L, 0)
        updateState {
            copy(
                restTimerSecondsRemaining = 0,
                restTimerEndEpochMs = 0L,
                isRestTimerActive = false
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        restTimerJob?.cancel()
        PlatformBridge.setRestTimerExternalListener(null)
    }
}

private data class WorkoutInitData(
    val active: Workout?,
    val exercises: List<Exercise>,
    val prefs: UserPreferencesData,
    val history: List<Workout>
)
