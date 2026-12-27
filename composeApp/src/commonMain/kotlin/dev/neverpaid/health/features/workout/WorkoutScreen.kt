package dev.neverpaid.health.features.workout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.neverpaid.health.core.audio.AthleteSoundManager
import dev.neverpaid.health.core.designsystem.AccentLime
import dev.neverpaid.health.core.designsystem.AccentLimeDark
import dev.neverpaid.health.core.designsystem.AccentLimeSubtle
import dev.neverpaid.health.core.designsystem.AmberWarm
import dev.neverpaid.health.core.designsystem.AnimatedExerciseFramesCard
import dev.neverpaid.health.core.designsystem.BorderLilac
import dev.neverpaid.health.core.designsystem.CrimsonRed
import dev.neverpaid.health.core.designsystem.CtaBg
import dev.neverpaid.health.core.designsystem.CtaFg
import dev.neverpaid.health.core.designsystem.DarkBackground
import dev.neverpaid.health.core.designsystem.DarkSurface
import dev.neverpaid.health.core.designsystem.DarkSurfaceElevated
import dev.neverpaid.health.core.designsystem.DarkSurfaceHigh
import dev.neverpaid.health.core.designsystem.EmeraldBg
import dev.neverpaid.health.core.designsystem.EmeraldBorder
import dev.neverpaid.health.core.designsystem.EmeraldSuccess
import dev.neverpaid.health.core.designsystem.ExerciseInfoBottomSheet
import dev.neverpaid.health.core.designsystem.ExercisePickerBottomSheet
import dev.neverpaid.health.core.designsystem.ExerciseThumbnail
import dev.neverpaid.health.core.designsystem.ExerciseThumbnailSize
import dev.neverpaid.health.core.designsystem.GymCard
import dev.neverpaid.health.core.designsystem.GymDivider
import dev.neverpaid.health.core.designsystem.GymEmptyCard
import dev.neverpaid.health.core.designsystem.GymInkOnLight
import dev.neverpaid.health.core.designsystem.GymInnerWell
import dev.neverpaid.health.core.designsystem.GymKicker
import dev.neverpaid.health.core.designsystem.GymOutlineButton
import dev.neverpaid.health.core.designsystem.GymPageHeader
import dev.neverpaid.health.core.designsystem.GymPrimaryButton
import dev.neverpaid.health.core.designsystem.GymProgressBar
import dev.neverpaid.health.core.designsystem.GymTextField
import dev.neverpaid.health.core.designsystem.GymWell
import dev.neverpaid.health.core.designsystem.GymWhiteButton
import dev.neverpaid.health.core.designsystem.HeroMuted
import dev.neverpaid.health.core.designsystem.InkWhite
import dev.neverpaid.health.core.designsystem.InteractivePlateCalculator
import dev.neverpaid.health.core.designsystem.RestTimerFloatingBar
import dev.neverpaid.health.core.designsystem.RoyalHeroCard
import dev.neverpaid.health.core.designsystem.RoyalWell
import dev.neverpaid.health.core.designsystem.SetTypeBadge
import dev.neverpaid.health.core.designsystem.SurfaceLilac
import dev.neverpaid.health.core.designsystem.SurfaceWhite
import dev.neverpaid.health.core.designsystem.TextMuted
import dev.neverpaid.health.core.designsystem.TextPrimary
import dev.neverpaid.health.core.designsystem.TextSecondary
import dev.neverpaid.health.core.designsystem.TextSoft
import dev.neverpaid.health.core.designsystem.VioletPrimary
import dev.neverpaid.health.core.designsystem.localizeMuscleName
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.math.SetHistoryCalculator
import dev.neverpaid.health.core.math.SimpleWorkoutMath
import dev.neverpaid.health.core.math.StrengthCalculator
import dev.neverpaid.health.core.mvi.CollectEffect
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.domain.model.Workout
import dev.neverpaid.health.domain.model.WorkoutExercise
import dev.neverpaid.health.domain.model.WorkoutSet
import kotlinx.coroutines.delay
import kotlin.math.round

private enum class FinishSheetStage {
    CONFIRM_INCOMPLETE,
    SUMMARY
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutRoute(
    viewModel: WorkoutViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDiscardSheet by remember { mutableStateOf(false) }
    var finishSheetStage by remember { mutableStateOf<FinishSheetStage?>(null) }
    var completedSummaryWorkout by remember { mutableStateOf<Workout?>(null) }
    var warmupExercise by remember { mutableStateOf<WorkoutExercise?>(null) }
    var plateCalculatorWeightKg by remember { mutableStateOf<Double?>(null) }
    var plateCalculatorTargetExId by remember { mutableStateOf<String?>(null) }
    var plateCalculatorTargetSetId by remember { mutableStateOf<String?>(null) }
    var restSheetTotalSeconds by remember { mutableIntStateOf(90) }
    var showRestSheet by remember { mutableStateOf(false) }
    var lastRestPresetSeconds by remember { mutableIntStateOf(90) }

    LaunchedEffect(state.isRestTimerActive, state.restTimerSecondsRemaining, state.restTimerTotalSeconds) {
        if (state.isRestTimerActive) {
            restSheetTotalSeconds = maxOf(state.restTimerTotalSeconds, state.restTimerSecondsRemaining, 1)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onAction(WorkoutUiAction.OnSyncRestTimer)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is WorkoutUiEffect.WorkoutFinishedSummary -> completedSummaryWorkout = effect.workout
            WorkoutUiEffect.NavigateBack -> onNavigateBack()
            WorkoutUiEffect.TriggerHaptic -> PlatformBridge.vibrate()
            is WorkoutUiEffect.ShowToast -> PlatformBridge.showToast(effect.message)
        }
    }

    val workout = state.workout

    WorkoutScreen(
        state = state,
        restPresetSeconds = lastRestPresetSeconds,
        restTotalSeconds = restSheetTotalSeconds,
        onAction = viewModel::onAction,
        onMinimize = onNavigateBack,
        onRequestFinish = {
            if (workout != null) {
                val hasIncomplete = workout.exercises.any { ex -> ex.sets.any { !it.isCompleted } }
                if (hasIncomplete) {
                    finishSheetStage = FinishSheetStage.CONFIRM_INCOMPLETE
                } else {
                    viewModel.onAction(WorkoutUiAction.OnFinishWorkoutClick)
                }
            }
        },
        onRequestDiscard = { showDiscardSheet = true },
        onOpenWarmup = { ex -> warmupExercise = ex },
        onOpenPlates = { exId, setId, wKg ->
            plateCalculatorTargetExId = exId
            plateCalculatorTargetSetId = setId
            plateCalculatorWeightKg = wKg.coerceAtLeast(20.0)
        },
        onStartOrOpenRest = { secs ->
            lastRestPresetSeconds = secs
            restSheetTotalSeconds = secs
            if (!state.isRestTimerActive) {
                viewModel.onAction(WorkoutUiAction.OnStartManualRestTimer(secs))
            }
            showRestSheet = true
        },
        onCycleRestPreset = {
            val presets = listOf(60, 90, 120, 180)
            val nextIdx = (presets.indexOf(lastRestPresetSeconds) + 1) % presets.size
            lastRestPresetSeconds = presets[nextIdx]
            restSheetTotalSeconds = lastRestPresetSeconds
            viewModel.onAction(WorkoutUiAction.OnStartManualRestTimer(lastRestPresetSeconds))
        },
        modifier = modifier
    )

    if (state.showExercisePicker) {
        val strings = LocalDudaStrings.current
        ExercisePickerBottomSheet(
            exercises = state.availableExercises,
            title = if (state.swappingExerciseId != null) {
                strings.workoutSwapBtn
            } else {
                strings.exercisePickTitle
            },
            onSelectExercise = { ex ->
                viewModel.onAction(WorkoutUiAction.OnSelectExerciseToAdd(ex))
            },
            onInspectExercise = { ex ->
                viewModel.onAction(WorkoutUiAction.OnInspectExercise(ex))
            },
            onDismiss = {
                viewModel.onAction(WorkoutUiAction.OnCloseExercisePicker)
            }
        )
    }

    if (state.inspectedExercise != null) {
        ExerciseInfoBottomSheet(
            exercise = state.inspectedExercise!!,
            onDismiss = {
                viewModel.onAction(WorkoutUiAction.OnInspectExercise(null))
            }
        )
    }

    if (warmupExercise != null) {
        WarmupCalculatorBottomSheet(
            isOpen = true,
            workingWeightKg = warmupExercise?.sets?.lastOrNull { it.weightKg > 0 }?.weightKg
                ?: warmupExercise?.sets?.firstOrNull { (it.previousWeightKg ?: 0.0) > 0 }?.previousWeightKg
                ?: 80.0,
            exerciseName = warmupExercise?.exerciseName ?: "",
            onDismiss = { warmupExercise = null },
            onApplyWarmupSets = { sets ->
                val exId = warmupExercise?.id ?: warmupExercise?.exerciseId ?: ""
                if (exId.isNotEmpty()) {
                    viewModel.onAction(WorkoutUiAction.OnApplyWarmupSets(exId, sets))
                }
                warmupExercise = null
            }
        )
    }

    if (state.historySheetExerciseId != null) {
        val exerciseHistory = remember(state.workoutHistory, state.historySheetExerciseId) {
            SetHistoryCalculator.extractExerciseHistory(
                workouts = state.workoutHistory,
                exerciseId = state.historySheetExerciseId ?: "",
                exerciseName = state.historySheetExerciseName ?: ""
            )
        }

        ExerciseSetHistoryBottomSheet(
            exerciseName = state.historySheetExerciseName ?: "",
            initialSetNumber = state.historySheetSetNumber,
            history = exerciseHistory,
            isKgUnit = state.isKgUnit,
            onApplyValues = { w, r ->
                val setId = state.historySheetActiveSetId ?: ""
                val ownerExId = workout?.exercises?.find { ex -> ex.sets.any { it.id == setId } }?.id
                    ?: state.historySheetExerciseId
                    ?: ""
                if (ownerExId.isNotEmpty() && setId.isNotEmpty()) {
                    viewModel.onAction(WorkoutUiAction.OnApplySetValues(ownerExId, setId, w, r))
                }
                viewModel.onAction(WorkoutUiAction.OnCloseSetHistorySheet)
            },
            onDismiss = {
                viewModel.onAction(WorkoutUiAction.OnCloseSetHistorySheet)
            }
        )
    }

    if (plateCalculatorWeightKg != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { plateCalculatorWeightKg = null },
            sheetState = sheetState,
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = { SheetDragHandle() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding()
            ) {
                Text(
                    text = LocalDudaStrings.current.plateCalculatorTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))
                InteractivePlateCalculator(
                    initialWeightKg = plateCalculatorWeightKg ?: 60.0,
                    onWeightConfirmed = { confirmedKg ->
                        val exId = plateCalculatorTargetExId
                        val setId = plateCalculatorTargetSetId
                        if (!exId.isNullOrBlank() && !setId.isNullOrBlank()) {
                            viewModel.onAction(WorkoutUiAction.OnUpdateWeight(exId, setId, confirmedKg))
                        }
                        plateCalculatorWeightKg = null
                    }
                )
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (showRestSheet && workout != null) {
        WorkoutRestModalSheet(
            secondsRemaining = state.restTimerSecondsRemaining.coerceAtLeast(0),
            totalSeconds = restSheetTotalSeconds.coerceAtLeast(1),
            restPresetSeconds = lastRestPresetSeconds,
            workout = workout,
            isKgUnit = state.isKgUnit,
            onAddSeconds = { viewModel.onAction(WorkoutUiAction.OnRestTimerAddSeconds(it)) },
            onSkip = {
                viewModel.onAction(WorkoutUiAction.OnRestTimerSkip)
                showRestSheet = false
            },
            onCyclePreset = {
                val presets = listOf(60, 90, 120, 180)
                val nextIdx = (presets.indexOf(lastRestPresetSeconds) + 1) % presets.size
                lastRestPresetSeconds = presets[nextIdx]
                restSheetTotalSeconds = lastRestPresetSeconds
                viewModel.onAction(WorkoutUiAction.OnStartManualRestTimer(lastRestPresetSeconds))
            },
            onDismiss = { showRestSheet = false }
        )
    }

    val activeStage = finishSheetStage
    if (activeStage != null && workout != null) {
        WorkoutFinishModalSheet(
            stage = activeStage,
            workout = workout,
            startTimeEpochMs = state.workoutStartTimeEpochMs,
            isKgUnit = state.isKgUnit,
            isFinishing = state.isFinishing,
            onProceedToSummary = {
                finishSheetStage = null
                viewModel.onAction(WorkoutUiAction.OnFinishWorkoutClick)
            },
            onConfirmSave = {
                finishSheetStage = null
                viewModel.onAction(WorkoutUiAction.OnFinishWorkoutClick)
            },
            onDismiss = { finishSheetStage = null }
        )
    }

    if (completedSummaryWorkout != null) {
        val summaryWorkout = completedSummaryWorkout!!
        WorkoutFinishModalSheet(
            stage = FinishSheetStage.SUMMARY,
            workout = summaryWorkout,
            startTimeEpochMs = summaryWorkout.startTimeEpochMs,
            isKgUnit = state.isKgUnit,
            isFinishing = false,
            onProceedToSummary = {},
            onConfirmSave = {
                completedSummaryWorkout = null
                onNavigateBack()
            },
            onDismiss = {
                completedSummaryWorkout = null
                onNavigateBack()
            }
        )
    }

    if (showDiscardSheet) {
        WorkoutDiscardModalSheet(
            onConfirmDiscard = {
                showDiscardSheet = false
                viewModel.onAction(WorkoutUiAction.OnDiscardWorkoutClick)
            },
            onDismiss = { showDiscardSheet = false }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorkoutScreen(
    state: WorkoutUiState,
    restPresetSeconds: Int = 90,
    restTotalSeconds: Int = 90,
    onAction: (WorkoutUiAction) -> Unit,
    onMinimize: () -> Unit = {},
    onRequestFinish: () -> Unit = { onAction(WorkoutUiAction.OnFinishWorkoutClick) },
    onRequestDiscard: () -> Unit = {},
    onOpenWarmup: (WorkoutExercise) -> Unit = {},
    onOpenPlates: (String, String, Double) -> Unit = { _, _, _ -> },
    onStartOrOpenRest: (Int) -> Unit = { onAction(WorkoutUiAction.OnStartManualRestTimer(it)) },
    onCycleRestPreset: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode
    val workout = state.workout
    var showSessionNoteEditor by remember { mutableStateOf(false) }
    var sessionTitleDraft by remember(workout?.id, workout?.title) { mutableStateOf(workout?.title ?: "") }
    var sessionNotesDraft by remember(workout?.id) { mutableStateOf(workout?.notes ?: "") }

    var elapsedSeconds by remember(state.workoutStartTimeEpochMs) { mutableStateOf(0L) }
    LaunchedEffect(state.workoutStartTimeEpochMs, workout?.id) {
        while (true) {
            val nowMs = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
            val start = if (state.workoutStartTimeEpochMs > 0L) state.workoutStartTimeEpochMs else nowMs
            elapsedSeconds = ((nowMs - start) / 1000L).coerceAtLeast(0L)
            delay(1000L)
        }
    }

    if (workout == null) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = DarkBackground
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                GymPageHeader(
                    title = strings.navWorkouts,
                    subtitle = strings.noData
                )
            }
        }
        return
    }

    val workoutMathSummary = remember(workout, elapsedSeconds) {
        SimpleWorkoutMath.summarizeWorkout(workout.exercises, elapsedSeconds)
    }
    val totalVolumeKg = workoutMathSummary.totalVolumeKg
    val totalSetsCount = remember(workout) {
        workout.exercises.sumOf { it.sets.size }
    }
    val completedSetsCount = remember(workout) {
        workout.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    val setsProgress = if (totalSetsCount > 0) {
        (completedSetsCount.toFloat() / totalSetsCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val displayTotalVolume = if (state.isKgUnit) totalVolumeKg else StrengthCalculator.kgToLbs(totalVolumeKg)
    val unitLabel = if (state.isKgUnit) strings.unitKg else strings.unitLbs
    val volumeOrCardioLabel = when {
        totalVolumeKg > 0.0 && workoutMathSummary.cardioMinutes > 0.0 -> {
            "${formatRoundedInt(displayTotalVolume)} $unitLabel · ${formatCleanWeight(workoutMathSummary.cardioMinutes)} ${strings.unitMin}"
        }
        workoutMathSummary.cardioDistanceKm > 0.0 || workoutMathSummary.cardioMinutes > 0.0 -> {
            val kmPart = if (workoutMathSummary.cardioDistanceKm > 0.0) "${formatCleanWeight(workoutMathSummary.cardioDistanceKm)} ${strings.unitKm} · " else ""
            "$kmPart${formatCleanWeight(workoutMathSummary.cardioMinutes)} ${strings.unitMin}"
        }
        else -> "${formatRoundedInt(displayTotalVolume)} $unitLabel"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurface)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceHigh)
                            .clickable(onClick = onMinimize)
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⌄ ${strings.commonMinimize}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 1
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = workout.title.ifBlank { strings.navWorkouts },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showSessionNoteEditor = !showSessionNoteEditor }
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CtaBg)
                            .clickable(onClick = onRequestFinish)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.workoutFinish,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CtaFg,
                            maxLines = 1
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "⏱ ${formatElapsedShort(elapsedSeconds)} · $completedSetsCount/$totalSetsCount · $volumeOrCardioLabel",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (workout.notes.isNotBlank()) "${strings.workoutNoteBtn} •" else strings.workoutNoteBtn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (showSessionNoteEditor || workout.notes.isNotBlank()) AccentLime else TextSecondary,
                            modifier = Modifier.clickable { showSessionNoteEditor = !showSessionNoteEditor }
                        )
                        Text(
                            text = strings.workoutDiscard,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CrimsonRed,
                            modifier = Modifier.clickable(onClick = onRequestDiscard)
                        )
                    }
                }

                GymProgressBar(
                    progress = setsProgress,
                    heightDp = 3,
                    color = EmeraldSuccess,
                    trackColor = BorderLilac
                )
            }
        },
        bottomBar = {
            if (state.isRestTimerActive && state.restTimerSecondsRemaining > 0) {
                RestTimerFloatingBar(
                    secondsRemaining = state.restTimerSecondsRemaining,
                    totalSeconds = restTotalSeconds.coerceAtLeast(15),
                    onAddSeconds = { onAction(WorkoutUiAction.OnRestTimerAddSeconds(it)) },
                    onSkip = { onAction(WorkoutUiAction.OnRestTimerSkip) }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showSessionNoteEditor || workout.notes.isNotBlank()) {
                item(key = "session_notes_editor", contentType = "notes") {
                    GymCard {
                        if (showSessionNoteEditor) {
                            Text(
                                text = when (lang) {
                                    "uz" -> "Mashg'ulot nomi va izohi"
                                    "en" -> "Workout title & notes"
                                    else -> "Название и заметка к тренировке"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            GymTextField(
                                value = sessionTitleDraft,
                                onValueChange = {
                                    sessionTitleDraft = it
                                    onAction(WorkoutUiAction.OnUpdateWorkoutTitle(it))
                                },
                                placeholder = "Push Hypertrophy",
                                singleLine = true
                            )
                            GymTextField(
                                value = sessionNotesDraft,
                                onValueChange = {
                                    sessionNotesDraft = it
                                    onAction(WorkoutUiAction.OnUpdateWorkoutNotes(it))
                                },
                                placeholder = when (lang) {
                                    "uz" -> "Holat, ishchi og'irliklar, eslatma..."
                                    "en" -> "Feeling, working weights, cue for next time..."
                                    else -> "Самочувствие, рабочие веса, заметка..."
                                },
                                singleLine = false
                            )
                        } else {
                            Text(
                                text = workout.notes,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showSessionNoteEditor = true }
                            )
                        }
                    }
                }
            }

            if (workout.exercises.isEmpty()) {
                item(key = "empty_exercises_card", contentType = "empty") {
                    GymEmptyCard(
                        title = when (lang) {
                            "uz" -> "Hozircha mashqlar yo'q"
                            "en" -> "No exercises yet"
                            else -> "Упражнений пока нет"
                        },
                        description = when (lang) {
                            "uz" -> "Yondashuvlarni yozish uchun katalogdan mashq qo'shing."
                            "en" -> "Add exercises from the catalog to start logging sets."
                            else -> "Добавьте упражнения из каталога, чтобы начать фиксировать подходы."
                        },
                        primaryActionLabel = strings.workoutAddExercise,
                        onPrimaryAction = { onAction(WorkoutUiAction.OnOpenExercisePicker) }
                    )
                }
            } else {
                itemsIndexed(
                    items = workout.exercises,
                    key = { idx, ex -> "${ex.id}_$idx" },
                    contentType = { _, _ -> "exercise_card" }
                ) { _, exercise ->
                    val prevNoteFromApi = remember(state.previousNotesMap, exercise.exerciseId, exercise.exerciseName) {
                        val canon = SetHistoryCalculator.canonicalExerciseKey(exercise.exerciseName)
                        val clean = SetHistoryCalculator.cleanStringAlphanumeric(exercise.exerciseName)
                        val norm = SetHistoryCalculator.normalizeExerciseName(exercise.exerciseName)
                        state.previousNotesMap[exercise.exerciseId]?.note
                            ?: state.previousNotesMap[exercise.exerciseName]?.note
                            ?: state.previousNotesMap[exercise.exerciseName.lowercase()]?.note
                            ?: clean.takeIf { it.isNotEmpty() }?.let { state.previousNotesMap[it]?.note }
                            ?: norm.takeIf { it.isNotEmpty() }?.let { state.previousNotesMap[it]?.note }
                            ?: canon.takeIf { it.isNotEmpty() }?.let { state.previousNotesMap[it]?.note }
                            ?: canon.takeIf { it.isNotEmpty() }?.let { key ->
                                state.previousNotesMap.entries.firstOrNull { (k, v) ->
                                    v.note.isNotBlank() && SetHistoryCalculator.canonicalExerciseKey(k) == key
                                }?.value?.note
                            }
                    }
                    val prevNoteFromHistory = remember(state.workoutHistory, exercise.exerciseId, exercise.exerciseName) {
                        state.workoutHistory.firstNotNullOfOrNull { w ->
                            w.exercises.find {
                                it.exerciseId == exercise.exerciseId ||
                                    it.exerciseName.equals(exercise.exerciseName, ignoreCase = true)
                            }?.notes?.trim()?.takeIf { it.isNotEmpty() }
                        }
                    }
                    val effectivePreviousNote = prevNoteFromApi?.takeIf { it.isNotBlank() } ?: prevNoteFromHistory

                    WorkoutExerciseCard(
                        exercise = exercise,
                        previousNote = effectivePreviousNote,
                        workoutHistory = state.workoutHistory,
                        isKgUnit = state.isKgUnit,
                        restPresetSeconds = restPresetSeconds,
                        onInspect = { onAction(WorkoutUiAction.OnInspectExercise(exercise.exercise)) },
                        onSwap = { onAction(WorkoutUiAction.OnOpenSwapExercisePicker(exercise.id)) },
                        onRemove = { onAction(WorkoutUiAction.OnRemoveExercise(exercise.id)) },
                        onUpdateNotes = { notes -> onAction(WorkoutUiAction.OnUpdateExerciseNotes(exercise.id, notes)) },
                        onUpdateWeight = { setId, wKg -> onAction(WorkoutUiAction.OnUpdateWeight(exercise.id, setId, wKg)) },
                        onUpdateReps = { setId, reps -> onAction(WorkoutUiAction.OnUpdateReps(exercise.id, setId, reps)) },
                        onUpdateDurationSec = { setId, sec -> onAction(WorkoutUiAction.OnUpdateDurationSeconds(exercise.id, setId, sec)) },
                        onApplyPrevious = { setId -> onAction(WorkoutUiAction.OnApplyPreviousSet(exercise.id, setId)) },
                        onOpenSetHistory = { setNumber, setId ->
                            onAction(
                                WorkoutUiAction.OnOpenSetHistorySheet(
                                    exerciseId = exercise.exerciseId,
                                    exerciseName = exercise.exerciseName,
                                    setNumber = setNumber,
                                    setId = setId
                                )
                            )
                        },
                        onToggleSetComplete = { setId -> onAction(WorkoutUiAction.OnToggleSetComplete(exercise.id, setId)) },
                        onToggleSetType = { setId -> onAction(WorkoutUiAction.OnToggleSetType(exercise.id, setId)) },
                        onAddSet = { onAction(WorkoutUiAction.OnAddSet(exercise.id)) },
                        onDeleteSet = { setId -> onAction(WorkoutUiAction.OnDeleteSet(exercise.id, setId)) },
                        onOpenWarmup = { onOpenWarmup(exercise) },
                        onOpenPlates = { setId, wKg -> onOpenPlates(exercise.id, setId, wKg) },
                        onOpenRest = { onStartOrOpenRest(restPresetSeconds) }
                    )
                }

                item(key = "add_exercise_footer", contentType = "footer") {
                    GymOutlineButton(
                        text = strings.workoutAddExercise,
                        onClick = { onAction(WorkoutUiAction.OnOpenExercisePicker) },
                        fillWidth = true,
                        textColor = AccentLime
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WorkoutExerciseCard(
    exercise: WorkoutExercise,
    previousNote: String? = null,
    workoutHistory: List<Workout>,
    isKgUnit: Boolean,
    restPresetSeconds: Int,
    onInspect: () -> Unit,
    onSwap: () -> Unit,
    onRemove: () -> Unit,
    onUpdateNotes: (String) -> Unit,
    onUpdateWeight: (String, Double) -> Unit,
    onUpdateReps: (String, Int) -> Unit,
    onUpdateDurationSec: (String, Int) -> Unit,
    onApplyPrevious: (String) -> Unit,
    onOpenSetHistory: (Int, String) -> Unit,
    onToggleSetComplete: (String) -> Unit,
    onToggleSetType: (String) -> Unit,
    onAddSet: () -> Unit,
    onDeleteSet: (String) -> Unit,
    onOpenWarmup: () -> Unit,
    onOpenPlates: (String, Double) -> Unit,
    onOpenRest: () -> Unit
) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode
    val unitLabel = if (isKgUnit) strings.unitKg else strings.unitLbs

    val isDurationOnly = remember(exercise.exerciseName, exercise.measurementType) {
        SimpleWorkoutMath.isDurationOnlyExercise(exercise.exerciseName, exercise.measurementType)
    }
    val isCardio = remember(exercise.exerciseName, exercise.measurementType, isDurationOnly) {
        !isDurationOnly && SimpleWorkoutMath.isCardioOrDurationExercise(exercise.exerciseName, exercise.measurementType)
    }
    val isBodyweight = remember(exercise.equipment, exercise.measurementType, isDurationOnly, isCardio) {
        !isDurationOnly && !isCardio && SimpleWorkoutMath.isBodyweightExercise(exercise.equipment, exercise.measurementType)
    }
    val supportsPlates = remember(exercise.equipment, exercise.measurementType) {
        SimpleWorkoutMath.isBarbellPlateEligible(exercise.equipment, exercise.measurementType)
    }

    val exerciseHistory = remember(workoutHistory, exercise.exerciseId, exercise.exerciseName) {
        SetHistoryCalculator.extractExerciseHistory(
            workouts = workoutHistory,
            exerciseId = exercise.exerciseId,
            exerciseName = exercise.exerciseName
        )
    }
    val prData = remember(exerciseHistory) {
        SetHistoryCalculator.getAllTimePR(exerciseHistory)
    }
    val prRecord = prData.bestRecord
    val latestHistorySets = remember(exerciseHistory) {
        SetHistoryCalculator.latestWorkoutSets(exerciseHistory)
    }
    val resolvePrevValues: (WorkoutSet, Int) -> Pair<Double?, Int?> = { s, idx ->
        if (s.previousWeightKg != null && s.previousReps != null) {
            s.previousWeightKg to s.previousReps
        } else {
            val fallback = SetHistoryCalculator.findPreviousRecordForSet(latestHistorySets, s.setNumber, idx)
            (s.previousWeightKg ?: fallback?.weightKg) to (s.previousReps ?: fallback?.reps)
        }
    }

    var selectedSetId by remember(exercise.id, exercise.sets.size) {
        mutableStateOf(
            exercise.sets.firstOrNull { !it.isCompleted }?.id
                ?: exercise.sets.firstOrNull()?.id
                ?: ""
        )
    }
    val activeSet = exercise.sets.find { it.id == selectedSetId }
        ?: exercise.sets.firstOrNull { !it.isCompleted }
        ?: exercise.sets.firstOrNull()

    var noteExpanded by remember { mutableStateOf(exercise.notes.isNotBlank()) }
    var editingNotes by remember { mutableStateOf(false) }
    var motionExpanded by remember { mutableStateOf(false) }
    var actionsExpanded by remember { mutableStateOf(false) }
    var noteDraft by remember(exercise.id, exercise.notes) { mutableStateOf(exercise.notes) }

    val muscleLabel = localizeMuscleName(exercise.primaryMuscleGroup, lang)
    val plateWeightKg = activeSet?.weightKg?.takeIf { it > 0 }
        ?: exercise.sets.lastOrNull { it.weightKg > 0 }?.weightKg
        ?: 60.0
    val plateHint = if (supportsPlates && isKgUnit && (activeSet?.weightKg ?: 0.0) >= 20.0) {
        SetHistoryCalculator.formatPlateBreakdown(activeSet?.weightKg ?: 0.0)
    } else null

    GymCard {
        // 1. Clean Exercise Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExerciseThumbnail(
                exerciseName = exercise.exerciseName.ifBlank { exercise.exercise.name },
                sourceId = exercise.exercise.sourceId,
                exerciseId = exercise.exerciseId,
                fallbackMuscle = exercise.primaryMuscleGroup,
                size = ExerciseThumbnailSize.MD,
                animate = motionExpanded,
                onClick = { motionExpanded = !motionExpanded }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = exercise.exerciseName.ifBlank { exercise.exercise.name },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    lineHeight = 22.sp,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(onClick = onInspect)
                )
                Text(
                    text = buildString {
                        append(muscleLabel)
                        if (plateHint != null) {
                            append(" · ")
                            append(plateHint)
                        }
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (prRecord != null) {
                    val prText = if (prRecord.weightKg > 0.0) {
                        val prW = if (isKgUnit) prRecord.weightKg else StrengthCalculator.kgToLbs(prRecord.weightKg)
                        "PR ${formatCleanWeight(prW)} $unitLabel × ${prRecord.reps} · ${strings.workoutHistoryLink}"
                    } else {
                        "PR BW × ${prRecord.reps} · ${strings.workoutHistoryLink}"
                    }
                    Text(
                        text = prText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberWarm,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.clickable {
                            onOpenSetHistory(activeSet?.setNumber ?: 1, activeSet?.id ?: "")
                        }
                    )
                } else {
                    Text(
                        text = "${strings.exerciseTechniqueLabel} →",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable(onClick = onInspect)
                    )
                }
            }
        }

        // 2. Minimalist Secondary Actions Strip + 1-Tap Take Previous Chip
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val activeSetIndex = exercise.sets.indexOfFirst { it.id == activeSet?.id }.coerceAtLeast(0)
            val (activePrevWeightKg, activePrevReps) = if (activeSet != null) {
                resolvePrevValues(activeSet, activeSetIndex)
            } else {
                null to null
            }
            if (activeSet != null &&
                !activeSet.isCompleted &&
                activeSet.weightKg == 0.0 &&
                activePrevWeightKg != null &&
                activePrevReps != null &&
                (activePrevWeightKg > 0.0 || isBodyweight)
            ) {
                val prevWDisp = if (isKgUnit) activePrevWeightKg else StrengthCalculator.kgToLbs(activePrevWeightKg)
                val chipLabel = if (activePrevWeightKg > 0.0) {
                    "${strings.workoutTakePrevPrefix} ${formatCleanWeight(prevWDisp)} × $activePrevReps"
                } else {
                    "${strings.workoutTakePrevPrefix} BW × $activePrevReps"
                }
                WorkoutUtilityChip(
                    text = chipLabel,
                    onClick = { onApplyPrevious(activeSet.id) },
                    backgroundColor = AccentLimeSubtle,
                    textColor = AccentLime
                )
            }

            val motionChipLabel = when (lang) {
                "uz" -> "⇄ Harakat"
                "en" -> "⇄ Motion"
                else -> "⇄ Движение"
            }
            WorkoutUtilityChip(
                text = motionChipLabel,
                onClick = { motionExpanded = !motionExpanded },
                backgroundColor = if (motionExpanded) AccentLimeSubtle else DarkSurfaceHigh,
                textColor = if (motionExpanded) AccentLime else TextSecondary
            )

            WorkoutUtilityChip(
                text = if (exercise.notes.isNotBlank() || !previousNote.isNullOrBlank()) "${strings.workoutNoteBtn} •" else strings.workoutNoteBtn,
                onClick = {
                    noteExpanded = true
                    editingNotes = !editingNotes
                },
                backgroundColor = if (exercise.notes.isNotBlank() || !previousNote.isNullOrBlank() || editingNotes) AccentLimeSubtle else DarkSurfaceHigh,
                textColor = if (exercise.notes.isNotBlank() || !previousNote.isNullOrBlank() || editingNotes) AccentLime else TextSecondary
            )
            WorkoutUtilityChip(
                text = if (actionsExpanded) "▴" else "···",
                onClick = { actionsExpanded = !actionsExpanded },
                backgroundColor = if (actionsExpanded) AccentLimeSubtle else DarkSurfaceHigh,
                textColor = if (actionsExpanded) AccentLime else TextSecondary
            )
        }

        AnimatedVisibility(visible = motionExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AnimatedExerciseFramesCard(
                    exerciseName = exercise.exerciseName.ifBlank { exercise.exercise.name },
                    sourceId = exercise.exercise.sourceId,
                    exerciseId = exercise.exerciseId,
                    primaryMuscle = exercise.primaryMuscleGroup,
                    lang = lang
                )
                Text(
                    text = "${strings.exerciseTechniqueLabel} →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentLime,
                    modifier = Modifier.clickable(onClick = onInspect)
                )
            }
        }

        AnimatedVisibility(visible = actionsExpanded) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isDurationOnly && !isCardio) {
                    WorkoutUtilityChip(
                        text = strings.workoutWarmupBtn,
                        onClick = {
                            actionsExpanded = false
                            onOpenWarmup()
                        },
                        textColor = TextSecondary
                    )
                }
                if (supportsPlates) {
                    WorkoutUtilityChip(
                        text = strings.workoutPlatesBtn,
                        onClick = {
                            actionsExpanded = false
                            onOpenPlates(activeSet?.id ?: "", plateWeightKg)
                        },
                        textColor = TextSecondary
                    )
                }
                WorkoutUtilityChip(
                    text = strings.workoutSwapBtn,
                    onClick = {
                        actionsExpanded = false
                        onSwap()
                    },
                    textColor = TextSecondary
                )
                WorkoutUtilityChip(
                    text = strings.workoutRemoveExerciseBtn,
                    onClick = {
                        actionsExpanded = false
                        onRemove()
                    },
                    textColor = CrimsonRed
                )
            }
        }

        // Previous Workout Note + Current Exercise Comment Editor / Viewer
        if (!previousNote.isNullOrBlank() || exercise.notes.isNotBlank() || editingNotes) {
            GymInnerWell {
                if (!previousNote.isNullOrBlank()) {
                    Text(
                        text = strings.workoutLastTimePrefix,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberWarm
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = previousNote,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextPrimary
                    )
                    if (exercise.notes.isNotBlank() || editingNotes) {
                        Spacer(modifier = Modifier.height(10.dp))
                        GymDivider()
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                if (exercise.notes.isNotBlank() || editingNotes) {
                    Text(
                        text = strings.workoutNoteBtn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AccentLime
                    )
                    if (editingNotes) {
                        Spacer(modifier = Modifier.height(8.dp))
                        GymTextField(
                            value = noteDraft,
                            onValueChange = {
                                noteDraft = it
                                onUpdateNotes(it)
                            },
                            placeholder = when (lang) {
                                "uz" -> "Texnika yoki og'irlik eslatmasi..."
                                "en" -> "Cue or working weight note..."
                                else -> "Пауза 1 сек в нижней точке, лопатки сведены..."
                            },
                            singleLine = false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GymPrimaryButton(
                                text = strings.save,
                                onClick = {
                                    onUpdateNotes(noteDraft.trim())
                                    editingNotes = false
                                    noteExpanded = noteDraft.isNotBlank()
                                }
                            )
                            GymOutlineButton(
                                text = strings.cancel,
                                onClick = {
                                    editingNotes = false
                                }
                            )
                        }
                    } else {
                        if (noteExpanded && exercise.notes.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = exercise.notes,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = TextSoft
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            WorkoutUtilityChip(
                                text = if (noteExpanded) strings.commonMinimize else strings.commonExpand,
                                onClick = { noteExpanded = !noteExpanded },
                                backgroundColor = GymWell,
                                textColor = TextSecondary
                            )
                            WorkoutUtilityChip(
                                text = strings.commonEdit,
                                onClick = {
                                    noteExpanded = true
                                    editingNotes = true
                                },
                                backgroundColor = GymWell,
                                textColor = AccentLime
                            )
                        }
                    }
                }
            }
        }

        // 3. Measurement-Type-Aware Sets Table
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.workoutColSet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(36.dp)
                )
                Text(
                    text = strings.workoutColPrev,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.95f)
                )
                if (!isDurationOnly) {
                    val firstColHeader = when {
                        isCardio -> strings.workoutColDistanceKm
                        isBodyweight -> strings.workoutColExtraWeightKg
                        isKgUnit -> strings.workoutColWeightKg
                        else -> strings.workoutColWeightLbs
                    }
                    Text(
                        text = firstColHeader,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.2.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                val secondColHeader = when {
                    isDurationOnly -> strings.workoutColDurationSec
                    isCardio -> strings.workoutColDurationMin
                    else -> strings.workoutColRepsLabel
                }
                Text(
                    text = secondColHeader,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(if (isDurationOnly) 1.3f else 0.9f)
                )
                Box(
                    modifier = Modifier.width(38.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✓",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMuted
                    )
                }
            }

            exercise.sets.forEachIndexed { idx, set ->
                val (fallbackPrevWeightKg, fallbackPrevReps) = resolvePrevValues(set, idx)
                WorkoutSetRow(
                    set = set,
                    fallbackPrevWeightKg = fallbackPrevWeightKg,
                    fallbackPrevReps = fallbackPrevReps,
                    isSelected = set.id == activeSet?.id,
                    isKgUnit = isKgUnit,
                    isDurationOnly = isDurationOnly,
                    isCardio = isCardio,
                    isBodyweight = isBodyweight,
                    onSelectSet = { selectedSetId = set.id },
                    onToggleSetType = {
                        selectedSetId = set.id
                        onToggleSetType(set.id)
                    },
                    onUpdateWeight = { onUpdateWeight(set.id, it) },
                    onUpdateReps = {
                        if (isDurationOnly) onUpdateDurationSec(set.id, it) else onUpdateReps(set.id, it)
                    },
                    onApplyPrevious = { onApplyPrevious(set.id) },
                    onOpenHistory = {
                        selectedSetId = set.id
                        onOpenSetHistory(set.setNumber, set.id)
                    },
                    onToggleComplete = {
                        selectedSetId = set.id
                        if (!set.isCompleted) {
                            val effectiveW = if (!isDurationOnly && !isBodyweight && set.weightKg == 0.0 && (fallbackPrevWeightKg ?: 0.0) > 0.0) {
                                fallbackPrevWeightKg!!
                            } else set.weightKg
                            val effectiveR = if (set.reps == 0 && (fallbackPrevReps ?: 0) > 0) fallbackPrevReps!! else set.reps
                            val isNewPr = !isDurationOnly && !isCardio && prRecord != null &&
                                effectiveW > 0 &&
                                effectiveR > 0 &&
                                ((StrengthCalculator.calculateE1RM(effectiveW, effectiveR) ?: 0.0) > prRecord.e1rmKg)
                            if (isNewPr) {
                                AthleteSoundManager.playPersonalRecordFanfare()
                            } else {
                                AthleteSoundManager.playSetComplete()
                            }
                            PlatformBridge.vibrate()
                        }
                        onToggleSetComplete(set.id)
                    }
                )
            }
        }

        // Active Set Quick Controls (Set Type, Quick Reps, History, Delete Set)
        if (activeSet != null) {
            val setTypeOrder = listOf("normal", "warmup", "drop", "failure")
            val setTypeLabels = when (lang) {
                "uz" -> listOf("Oddiy", "Chigalyozdi", "Drop", "Otkaz")
                "en" -> listOf("Normal", "Warmup", "Drop", "Failure")
                else -> listOf("Обычный", "Разминка", "Дроп", "Отказ")
            }
            val currentIdx = setTypeOrder.indexOf(activeSet.setType).coerceAtLeast(0)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(GymWell)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#${activeSet.setNumber}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.workoutHistoryLink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentLime,
                            modifier = Modifier.clickable {
                                onOpenSetHistory(activeSet.setNumber, activeSet.id)
                            }
                        )
                        if (exercise.sets.size > 1) {
                            Text(
                                text = strings.delete,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CrimsonRed,
                                modifier = Modifier.clickable {
                                    onDeleteSet(activeSet.id)
                                }
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    setTypeOrder.forEachIndexed { targetIdx, typeKey ->
                        val isTypeSelected = activeSet.setType == typeKey
                        WorkoutUtilityChip(
                            text = setTypeLabels[targetIdx],
                            onClick = {
                                val steps = (targetIdx - currentIdx + setTypeOrder.size) % setTypeOrder.size
                                repeat(steps) { onToggleSetType(activeSet.id) }
                            },
                            backgroundColor = if (isTypeSelected) AccentLime else DarkSurfaceHigh,
                            textColor = if (isTypeSelected) GymInkOnLight else TextSecondary
                        )
                    }
                    val presets = if (isDurationOnly) listOf(30, 45, 60) else if (isCardio) listOf(10, 20, 30) else listOf(10, 8, 6)
                    presets.forEach { preset ->
                        val activeVal = if (isDurationOnly) (activeSet.durationSeconds ?: activeSet.reps) else activeSet.reps
                        val isPresetSelected = activeVal == preset
                        val suffix = when {
                            isDurationOnly -> strings.unitSec
                            isCardio -> strings.unitMin
                            else -> "×"
                        }
                        WorkoutUtilityChip(
                            text = "$preset$suffix",
                            onClick = {
                                if (isDurationOnly) onUpdateDurationSec(activeSet.id, preset)
                                else onUpdateReps(activeSet.id, preset)
                            },
                            backgroundColor = if (isPresetSelected) AccentLimeSubtle else DarkSurfaceHigh,
                            textColor = if (isPresetSelected) AccentLime else TextMuted
                        )
                    }
                }
            }
        }

        // Primary Footer Actions: + Подход & Отдых
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GymOutlineButton(
                text = strings.workoutAddSet,
                onClick = onAddSet,
                textColor = AccentLime,
                modifier = Modifier.weight(1f)
            )
            GymOutlineButton(
                text = "${strings.focusRestLabel} ${formatCountdown(restPresetSeconds)}",
                onClick = onOpenRest,
                textColor = TextSecondary
            )
        }
    }
}

@Composable
private fun WorkoutSetRow(
    set: WorkoutSet,
    fallbackPrevWeightKg: Double? = set.previousWeightKg,
    fallbackPrevReps: Int? = set.previousReps,
    isSelected: Boolean,
    isKgUnit: Boolean,
    isDurationOnly: Boolean = false,
    isCardio: Boolean = false,
    isBodyweight: Boolean = false,
    onSelectSet: () -> Unit,
    onToggleSetType: () -> Unit,
    onUpdateWeight: (Double) -> Unit,
    onUpdateReps: (Int) -> Unit,
    onApplyPrevious: () -> Unit,
    onOpenHistory: () -> Unit,
    onToggleComplete: () -> Unit
) {
    val displayedWeight = if (isCardio || isKgUnit) set.weightKg else StrengthCalculator.kgToLbs(set.weightKg)
    val effectiveDurationOrReps = if (isDurationOnly) (set.durationSeconds ?: set.reps) else set.reps

    var weightFocused by remember { mutableStateOf(false) }
    var repsFocused by remember { mutableStateOf(false) }

    var weightText by remember(set.id, isKgUnit) {
        mutableStateOf(
            if (displayedWeight <= 0.0) "" else formatCleanWeight(displayedWeight)
        )
    }
    var repsText by remember(set.id) {
        mutableStateOf(if (effectiveDurationOrReps <= 0) "" else effectiveDurationOrReps.toString())
    }

    LaunchedEffect(set.weightKg, isKgUnit, weightFocused) {
        if (!weightFocused) {
            val w = if (isCardio || isKgUnit) set.weightKg else StrengthCalculator.kgToLbs(set.weightKg)
            weightText = if (w <= 0.0) "" else formatCleanWeight(w)
        }
    }

    LaunchedEffect(effectiveDurationOrReps, repsFocused) {
        if (!repsFocused) {
            repsText = if (effectiveDurationOrReps <= 0) "" else effectiveDurationOrReps.toString()
        }
    }

    val effectivePrevWeightKg = set.previousWeightKg ?: fallbackPrevWeightKg
    val effectivePrevReps = set.previousReps ?: fallbackPrevReps
    val hasPrev = effectivePrevWeightKg != null && effectivePrevReps != null
    val prevDisplayedW = if (effectivePrevWeightKg != null) {
        if (isCardio || isKgUnit) effectivePrevWeightKg else StrengthCalculator.kgToLbs(effectivePrevWeightKg)
    } else 0.0

    val rowBackground = when {
        set.isCompleted -> EmeraldBg
        isSelected -> SurfaceLilac
        else -> Color.Transparent
    }
    val inputBackground = if (set.isCompleted) SurfaceWhite else RoyalWell

    val weightBorder = when {
        weightFocused -> VioletPrimary
        set.isCompleted -> EmeraldBorder
        else -> BorderLilac
    }
    val repsBorder = when {
        repsFocused -> VioletPrimary
        set.isCompleted -> EmeraldBorder
        else -> BorderLilac
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(rowBackground)
            .clickable(onClick = onSelectSet)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. SET column (SetTypeBadge)
        SetTypeBadge(
            type = set.setType,
            setIndex = set.setNumber,
            onClick = onToggleSetType
        )

        // 2. ПРЕД column (Previous weight x reps or history trigger)
        Box(
            modifier = Modifier
                .weight(0.95f)
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                    onSelectSet()
                    if (hasPrev) {
                        onApplyPrevious()
                    } else {
                        onOpenHistory()
                    }
                }
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val prevLabel = when {
                !hasPrev -> "—"
                isDurationOnly -> "${effectivePrevReps}s"
                isBodyweight && prevDisplayedW <= 0.0 -> "BW×${effectivePrevReps}"
                else -> "${formatCleanWeight(prevDisplayedW)}×${effectivePrevReps}"
            }
            Text(
                text = prevLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (hasPrev) TextSecondary else TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }

        // 3. Weight / Distance / +Extra kg column (omitted for duration-only exercises like Plank!)
        if (!isDurationOnly) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(inputBackground)
                    .border(1.dp, weightBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = weightText,
                    onValueChange = { raw ->
                        var seenSeparator = false
                        val cleaned = buildString {
                            for (ch in raw) {
                                if (ch.isDigit()) {
                                    append(ch)
                                } else if ((ch == '.' || ch == ',') && !seenSeparator) {
                                    seenSeparator = true
                                    append(ch)
                                }
                            }
                        }.take(7)
                        weightText = cleaned
                        val normalized = cleaned.replace(',', '.')
                        val parsed = normalized.trimEnd('.').toDoubleOrNull() ?: 0.0
                        val kgVal = if (isCardio || isKgUnit) parsed else StrengthCalculator.lbsToKg(parsed)
                        onUpdateWeight(kgVal)
                    },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(AccentLime),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    decorationBox = { inner ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (weightText.isEmpty()) {
                                val placeholderText = when {
                                    hasPrev && prevDisplayedW > 0.0 -> formatCleanWeight(prevDisplayedW)
                                    isBodyweight -> "+0"
                                    else -> "0"
                                }
                                Text(
                                    text = placeholderText,
                                    color = TextMuted,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            weightFocused = focusState.isFocused
                            if (focusState.isFocused) onSelectSet()
                        }
                )
            }
        }

        // 4. Reps / Duration Min / Duration Sec column
        Box(
            modifier = Modifier
                .weight(if (isDurationOnly) 1.3f else 0.9f)
                .height(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(inputBackground)
                .border(1.dp, repsBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = repsText,
                onValueChange = { raw ->
                    val cleaned = raw.filter { it.isDigit() }.take(4)
                    repsText = cleaned
                    onUpdateReps(cleaned.toIntOrNull() ?: 0)
                },
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(AccentLime),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (repsText.isEmpty()) {
                            Text(
                                text = if (hasPrev && (set.previousReps ?: 0) > 0) "${set.previousReps}" else "0",
                                color = TextMuted,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focusState ->
                        repsFocused = focusState.isFocused
                        if (focusState.isFocused) onSelectSet()
                    }
            )
        }

        // 5. ✓ Completion Check Button
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (set.isCompleted) EmeraldSuccess else SurfaceLilac)
                .clickable(onClick = onToggleComplete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Mark set complete",
                tint = if (set.isCompleted) InkWhite else TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun WorkoutUtilityChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = DarkSurfaceHigh,
    textColor: Color = TextSecondary
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
private fun SheetDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = 12.dp, bottom = 4.dp)
            .width(40.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(DarkSurfaceElevated)
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WorkoutRestModalSheet(
    secondsRemaining: Int,
    totalSeconds: Int,
    restPresetSeconds: Int,
    workout: Workout,
    isKgUnit: Boolean,
    onAddSeconds: (Int) -> Unit,
    onSkip: () -> Unit,
    onCyclePreset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val strings = LocalDudaStrings.current
    val unitLabel = if (isKgUnit) strings.unitKg else strings.unitLbs
    val lastCompleted = remember(workout) { findLastCompletedSetInfo(workout) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding()
        ) {
            GymKicker(text = "Отдых")
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Время восстановиться",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = formatCountdown(secondsRemaining),
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp,
                color = AccentLime,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Осталось $secondsRemaining секунд",
                fontSize = 13.sp,
                color = TextSecondary,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Spacer(modifier = Modifier.height(14.dp))
            GymProgressBar(
                progress = (secondsRemaining.toFloat() / totalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                color = AccentLime
            )

            if (lastCompleted != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkSurfaceHigh)
                        .padding(14.dp)
                ) {
                    Text(
                        text = lastCompleted.exerciseName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    val lw = if (isKgUnit) lastCompleted.weightKg else StrengthCalculator.kgToLbs(lastCompleted.weightKg)
                    val lv = lw * lastCompleted.reps
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Последний подход · ${formatCleanWeight(lw)} $unitLabel × ${lastCompleted.reps} (${formatRoundedInt(lv)} $unitLabel)",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GymOutlineButton(
                    text = "−15 сек",
                    onClick = { onAddSeconds(-15) },
                    modifier = Modifier.weight(1f)
                )
                GymOutlineButton(
                    text = "+30 сек",
                    onClick = { onAddSeconds(30) },
                    modifier = Modifier.weight(1f)
                )
                GymOutlineButton(
                    text = formatCountdown(restPresetSeconds),
                    onClick = onCyclePreset,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            GymPrimaryButton(
                text = "Пропустить отдых",
                onClick = onSkip,
                fillWidth = true
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WorkoutFinishModalSheet(
    stage: FinishSheetStage,
    workout: Workout,
    startTimeEpochMs: Long,
    isKgUnit: Boolean,
    isFinishing: Boolean,
    onProceedToSummary: () -> Unit,
    onConfirmSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val strings = LocalDudaStrings.current
    val unitLabel = if (isKgUnit) strings.unitKg else strings.unitLbs

    val completedSetsCount = remember(workout) {
        workout.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    }
    val exactVolumeKg = remember(workout) {
        workout.exercises.sumOf { ex -> ex.sets.filter { it.isCompleted }.sumOf { it.weightKg * it.reps } }
    }
    val displayedExactVolume = if (isKgUnit) exactVolumeKg else StrengthCalculator.kgToLbs(exactVolumeKg)
    val tonnageStr = if (isKgUnit && exactVolumeKg >= 1000.0) {
        val tons = round((exactVolumeKg / 1000.0) * 100.0) / 100.0
        "${tons.toString().replace('.', ',')} т"
    } else {
        "${formatRoundedInt(displayedExactVolume)} $unitLabel"
    }

    val durationSeconds = remember(workout, startTimeEpochMs) {
        if (workout.durationSeconds > 0L) workout.durationSeconds
        else {
            val now = kotlinx.datetime.Clock.System.now().toEpochMilliseconds()
            val start = if (startTimeEpochMs > 0L) startTimeEpochMs else now
            ((now - start) / 1000L).coerceAtLeast(1L)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding()
        ) {
            when (stage) {
                FinishSheetStage.CONFIRM_INCOMPLETE -> {
                    val lang = strings.languageCode
                    Text(
                        text = when (lang) {
                            "uz" -> "Tugallanmagan yondashuvlar bor"
                            "en" -> "Unfinished sets remain"
                            else -> "Есть незавершённые подходы"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = when (lang) {
                            "uz" -> "Mashg'ulotga qayting yoki faqat belgilangan yondashuvlarni saqlang."
                            "en" -> "Return to your workout or save only the checked sets."
                            else -> "Вернитесь к тренировке или сохраните только отмеченные подходы."
                        },
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GymPrimaryButton(
                            text = when (lang) {
                                "uz" -> "Mashg'ulotga qaytish"
                                "en" -> "Back to workout"
                                else -> "Вернуться к тренировке"
                            },
                            onClick = onDismiss,
                            fillWidth = true
                        )
                        GymOutlineButton(
                            text = when (lang) {
                                "uz" -> "Belgilanganlarni saqlash"
                                "en" -> "Save checked sets"
                                else -> "Сохранить только отмеченные"
                            },
                            onClick = onProceedToSummary,
                            fillWidth = true
                        )
                    }
                }

                FinishSheetStage.SUMMARY -> {
                    val lang = strings.languageCode
                    // Figma Receipt Header: Emerald Checkmark Halo + Kicker + Headline
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(EmeraldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = InkWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        GymKicker(
                            text = when (lang) {
                                "uz" -> "Mashg'ulot yakunlandi"
                                "en" -> "Session complete"
                                else -> "Тренировка завершена"
                            },
                            color = EmeraldSuccess
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.workoutAwesome,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-0.6).sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = when (lang) {
                                "uz" -> "${workout.exercises.size} mashq · $completedSetsCount yondashuv"
                                "en" -> "${workout.exercises.size} exercises · $completedSetsCount sets"
                                else -> "${workout.exercises.size} упражнения · $completedSetsCount подходов"
                            },
                            fontSize = 14.sp,
                            color = TextSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(RoyalWell)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = strings.workoutTotalVolume.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tonnageStr,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = VioletPrimary,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(RoyalWell)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    "uz" -> "VAQT"
                                    "en" -> "DURATION"
                                    else -> "ВРЕМЯ"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMuted,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatCountdown(durationSeconds.toInt()),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }

                    if (workout.exercises.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(RoyalWell)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            workout.exercises.forEachIndexed { idx, ex ->
                                val exCompleted = ex.sets.count { it.isCompleted }
                                val exVol = ex.sets.filter { it.isCompleted }.sumOf { it.weightKg * it.reps }
                                val exDispVol = if (isKgUnit) exVol else StrengthCalculator.kgToLbs(exVol)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ex.exerciseName.ifBlank { ex.exercise.name },
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "$exCompleted · ${formatRoundedInt(exDispVol)} $unitLabel",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                }
                                if (idx < workout.exercises.lastIndex) {
                                    GymDivider()
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        GymPrimaryButton(
                            text = if (isFinishing) {
                                when (lang) {
                                    "uz" -> "Saqlanmoqda..."
                                    "en" -> "Saving..."
                                    else -> "Сохранение..."
                                }
                            } else {
                                strings.save
                            },
                            onClick = onConfirmSave,
                            enabled = !isFinishing,
                            fillWidth = true
                        )
                        GymOutlineButton(
                            text = when (lang) {
                                "uz" -> "Mashg'ulotga qaytish"
                                "en" -> "Back to workout"
                                else -> "Вернуться к тренировке"
                            },
                            onClick = onDismiss,
                            fillWidth = true
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorkoutDiscardModalSheet(
    onConfirmDiscard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val strings = LocalDudaStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = { SheetDragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = strings.workoutDiscardConfirmTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.workoutDiscardConfirmText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GymOutlineButton(
                    text = strings.cancel,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CrimsonRed)
                        .clickable(onClick = onConfirmDiscard),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.workoutDiscard,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkWhite
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private data class CompletedSetBrief(
    val exerciseName: String,
    val weightKg: Double,
    val reps: Int
)

private fun findLastCompletedSetInfo(workout: Workout): CompletedSetBrief? {
    for (ex in workout.exercises.asReversed()) {
        val last = ex.sets.asReversed().firstOrNull { it.isCompleted && it.weightKg > 0 && it.reps > 0 }
        if (last != null) {
            return CompletedSetBrief(
                exerciseName = ex.exerciseName.ifBlank { ex.exercise.name },
                weightKg = last.weightKg,
                reps = last.reps
            )
        }
    }
    return null
}

private fun formatElapsedShort(seconds: Long): String {
    val safe = seconds.coerceAtLeast(0L)
    val h = safe / 3600L
    val m = (safe % 3600L) / 60L
    val s = safe % 60L
    return if (h > 0) {
        "$h:${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
    } else {
        "$m:${s.toString().padStart(2, '0')}"
    }
}

private fun formatCountdown(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "$m:${s.toString().padStart(2, '0')}"
}

private fun formatCleanWeight(weight: Double): String {
    val rounded = round(weight * 10.0) / 10.0
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        rounded.toString()
    }
}

private fun formatRoundedInt(value: Double): String {
    val intVal = round(value).toLong()
    val raw = intVal.toString()
    if (raw.length <= 3) return raw
    val sb = StringBuilder()
    var count = 0
    for (i in raw.length - 1 downTo 0) {
        sb.append(raw[i])
        count++
        if (count % 3 == 0 && i > 0) {
            sb.append(' ')
        }
    }
    return sb.reverse().toString()
}
