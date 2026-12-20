package dev.neverpaid.health.features.progress

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.neverpaid.health.core.designsystem.AccentLime
import dev.neverpaid.health.core.designsystem.AccentLimeGlow
import dev.neverpaid.health.core.designsystem.AccentLimeSubtle
import dev.neverpaid.health.core.designsystem.AmberSubtle
import dev.neverpaid.health.core.designsystem.AmberWarm
import dev.neverpaid.health.core.designsystem.BorderDivider
import dev.neverpaid.health.core.designsystem.DarkBackground
import dev.neverpaid.health.core.designsystem.DarkSurface
import dev.neverpaid.health.core.designsystem.DarkSurfaceElevated
import dev.neverpaid.health.core.designsystem.DarkSurfaceHigh
import dev.neverpaid.health.core.designsystem.DualBarWeeklyComparisonChart
import dev.neverpaid.health.core.designsystem.EmeraldSuccess
import dev.neverpaid.health.core.designsystem.GymCard
import dev.neverpaid.health.core.designsystem.GymDivider
import dev.neverpaid.health.core.designsystem.GymInnerWell
import dev.neverpaid.health.core.designsystem.GymLabeledField
import dev.neverpaid.health.core.designsystem.GymLoadingCard
import dev.neverpaid.health.core.designsystem.GymOutlineButton
import dev.neverpaid.health.core.designsystem.GymPageHeader
import dev.neverpaid.health.core.designsystem.GymPillTab
import dev.neverpaid.health.core.designsystem.GymProgressBar
import dev.neverpaid.health.core.designsystem.GymSectionTitle
import dev.neverpaid.health.core.designsystem.GymStatTile
import dev.neverpaid.health.core.designsystem.HeroMuted
import dev.neverpaid.health.core.designsystem.IndigoCardBrush
import dev.neverpaid.health.core.designsystem.InkWhite
import dev.neverpaid.health.core.designsystem.InteractiveAnatomyHeatmap
import dev.neverpaid.health.core.designsystem.RoyalHeroBrush
import dev.neverpaid.health.core.designsystem.RoyalHeroCard
import dev.neverpaid.health.core.designsystem.TextMuted
import dev.neverpaid.health.core.designsystem.TextPrimary
import dev.neverpaid.health.core.designsystem.TextSecondary
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.math.SetHistoryCalculator
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.domain.model.PersonalRecord
import dev.neverpaid.health.domain.model.Workout
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.round

@Composable
fun ProgressRoute(
    viewModel: ProgressViewModel,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToBody: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { innerPadding ->
        ProgressScreen(
            state = state,
            onAction = viewModel::onAction,
            onNavigateToHistory = onNavigateToHistory,
            onNavigateToBody = onNavigateToBody,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

private data class ChartSamplePoint(
    val dateLabel: String,
    val maxWeightKg: Double,
    val bestE1rmKg: Double,
    val totalVolumeKg: Double
)

private data class EnrichedPrItem(
    val pr: PersonalRecord,
    val muscleBucket: String
)

private data class TonnageBarSample(
    val label: String,
    val subLabel: String,
    val volumeKg: Double
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onAction: (ProgressUiAction) -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToBody: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalDudaStrings.current

    if (state.isLoading && state.totalWorkouts == 0 && state.workoutHistory.isEmpty()) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "loading") {
                GymLoadingCard(
                    title = strings.progressTitle,
                    hint = strings.stateLoadingHint
                )
            }
        }
        return
    }

    val topTabs = listOf(
        strings.progressTabVolume,
        strings.progressTabMuscles,
        strings.progressTabStandards
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 10.dp,
            bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "top_tabs", contentType = "tabs") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topTabs.forEachIndexed { idx, label ->
                    GymPillTab(
                        text = label,
                        selected = state.selectedTab == idx,
                        onClick = { onAction(ProgressUiAction.OnSelectTab(idx)) }
                    )
                }
            }
        }

        when (state.selectedTab) {
            0 -> {
                item(key = "kpi_grid", contentType = "kpi") {
                    ProgressKpiGrid(state = state)
                }
                item(key = "progression_card", contentType = "progression") {
                    ExerciseProgressionCard(
                        workoutHistory = state.workoutHistory,
                        personalRecords = state.personalRecords
                    )
                }
                item(key = "records_card", contentType = "records") {
                    PersonalRecordsSectionCard(
                        personalRecords = state.personalRecords,
                        workoutHistory = state.workoutHistory
                    )
                }
                item(key = "footer_links", contentType = "links") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GymOutlineButton(
                            text = strings.navHistory,
                            onClick = onNavigateToHistory,
                            modifier = Modifier.weight(1f)
                        )
                        GymOutlineButton(
                            text = strings.navBody,
                            onClick = onNavigateToBody,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            1 -> {
                item(key = "weekly_balance_card", contentType = "balance") {
                    WeeklyBalanceCard(
                        muscleHypertrophySets = state.muscleHypertrophySets,
                        workoutHistory = state.workoutHistory
                    )
                }
                item(key = "tonnage_card", contentType = "tonnage") {
                    TonnageTrendCard(
                        weeklyVolumeBars = state.weeklyVolumeBars,
                        workoutHistory = state.workoutHistory
                    )
                }
                item(key = "footer_links_balance", contentType = "links") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GymOutlineButton(
                            text = strings.navHistory,
                            onClick = onNavigateToHistory,
                            modifier = Modifier.weight(1f)
                        )
                        GymOutlineButton(
                            text = strings.progressTabStandards,
                            onClick = { onAction(ProgressUiAction.OnSelectTab(2)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            else -> {
                item(key = "calculator_standards_card", contentType = "1rm") {
                    OneRepMaxAndStandardsCard(personalRecords = state.personalRecords)
                }
                item(key = "footer_links_1rm", contentType = "links") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GymOutlineButton(
                            text = strings.navHistory,
                            onClick = onNavigateToHistory,
                            modifier = Modifier.weight(1f)
                        )
                        GymOutlineButton(
                            text = strings.progressTabVolume,
                            onClick = { onAction(ProgressUiAction.OnSelectTab(0)) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressKpiGrid(state: ProgressUiState) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode.lowercase()
    val totalHoursNum = remember(state.workoutHistory) {
        val totalSec = state.workoutHistory.sumOf { it.durationSeconds.coerceAtLeast(0L) }
        val hrs = totalSec / 3600.0
        val rounded = round(hrs * 10.0) / 10.0
        if (rounded % 1.0 == 0.0) "${rounded.toInt()}" else "$rounded"
    }

    val (tonnageValue, tonnageUnit) = remember(state.totalVolumeKg, strings.summaryTonsUnit, strings.unitKg) {
        if (state.totalVolumeKg >= 1000.0) {
            val tons = round((state.totalVolumeKg / 1000.0) * 10.0) / 10.0
            val num = if (tons % 1.0 == 0.0) "${tons.toInt()}" else "$tons"
            num to strings.summaryTonsUnit
        } else {
            "${round(state.totalVolumeKg).toInt()}" to strings.unitKg
        }
    }
    val gymHoursLabel = when (lang) {
        "uz" -> "Zaldagi vaqt"
        "en" -> "Gym Time"
        else -> "Время в зале"
    }
    val hourUnit = when (lang) {
        "uz" -> "soat"
        "en" -> "h"
        else -> "ч"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GymStatTile(
                label = strings.workoutsDone,
                value = "${state.totalWorkouts}",
                modifier = Modifier.weight(1f)
            )
            GymStatTile(
                label = strings.workoutTotalVolume,
                value = tonnageValue,
                unit = tonnageUnit,
                valueColor = AccentLime,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GymStatTile(
                label = strings.progressHallOfFame,
                value = "${state.personalRecords.size}",
                valueColor = AmberWarm,
                modifier = Modifier.weight(1f)
            )
            GymStatTile(
                label = gymHoursLabel,
                value = totalHoursNum,
                unit = hourUnit,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseProgressionCard(
    workoutHistory: List<Workout>,
    personalRecords: List<PersonalRecord>
) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode.lowercase()
    val exerciseNames = remember(workoutHistory, personalRecords) {
        val fromHistory = workoutHistory.flatMap { it.exercises }.map { it.exerciseName }.filter { it.isNotBlank() }
        val fromPrs = personalRecords.map { it.exerciseName }.filter { it.isNotBlank() }
        val seenKeys = mutableSetOf<String>()
        (fromPrs + fromHistory).filter { name ->
            seenKeys.add(SetHistoryCalculator.canonicalExerciseKey(name))
        }
    }

    var selectedExerciseName by remember(exerciseNames) {
        mutableStateOf(exerciseNames.firstOrNull() ?: "")
    }
    var showExerciseSelectorSheet by remember { mutableStateOf(false) }
    var metricIndex by remember { mutableIntStateOf(0) } // 0: weight, 1: e1rm, 2: volume
    var rangeIndex by remember { mutableIntStateOf(1) } // 0: 1m, 1: 3m, 2: All

    val samples = remember(workoutHistory, selectedExerciseName, rangeIndex) {
        if (selectedExerciseName.isBlank()) {
            emptyList()
        } else {
            val targetKey = SetHistoryCalculator.canonicalExerciseKey(selectedExerciseName)
            val tz = TimeZone.currentSystemDefault()
            val nowMs = PlatformBridge.currentTimeMillis()
            val cutoffMs = when (rangeIndex) {
                0 -> nowMs - 30L * 86_400_000L
                1 -> nowMs - 90L * 86_400_000L
                else -> 0L
            }

            workoutHistory
                .filter { it.isFinished && it.startTimeEpochMs >= cutoffMs }
                .sortedBy { it.startTimeEpochMs }
                .mapNotNull { w ->
                    val matchingEx = w.exercises.filter {
                        SetHistoryCalculator.canonicalExerciseKey(it.exerciseName) == targetKey
                    }
                    if (matchingEx.isEmpty()) return@mapNotNull null

                    val sets = matchingEx.flatMap { it.sets }.filter { it.weightKg > 0 && it.reps > 0 }
                    if (sets.isEmpty()) return@mapNotNull null

                    val maxW = sets.maxOf { it.weightKg }
                    val best1RM = sets.maxOf { it.weightKg * (1.0 + it.reps / 30.0) }
                    val vol = sets.sumOf { it.weightKg * it.reps }
                    val date = Instant.fromEpochMilliseconds(w.startTimeEpochMs).toLocalDateTime(tz).date
                    val label = "${date.dayOfMonth.toString().padStart(2, '0')}.${date.monthNumber.toString().padStart(2, '0')}"

                    ChartSamplePoint(
                        dateLabel = label,
                        maxWeightKg = maxW,
                        bestE1rmKg = round(best1RM * 10.0) / 10.0,
                        totalVolumeKg = round(vol)
                    )
                }
        }
    }

    val values = samples.map { s ->
        when (metricIndex) {
            0 -> s.maxWeightKg
            1 -> s.bestE1rmKg
            else -> s.totalVolumeKg
        }
    }
    val currentMax = values.maxOrNull() ?: 0.0
    val firstVal = values.firstOrNull() ?: 0.0
    val deltaPct = if (firstVal > 0.0 && values.size >= 2) {
        round(((currentMax - firstVal) / firstVal) * 100.0).toInt()
    } else 0

    val sectionTitle = when (lang) {
        "uz" -> "Mashq progressiyasi"
        "en" -> "Exercise Progression"
        else -> "Прогрессия упражнения"
    }
    val changeBtnLabel = when (lang) {
        "uz" -> "Almashtirish"
        "en" -> "Change"
        else -> "Сменить"
    }
    val metricTabs = when (lang) {
        "uz" -> listOf("Vazn", "1TM", "Hajm")
        "en" -> listOf("Weight", "1RM", "Volume")
        else -> listOf("Вес", "1RM", "Объём")
    }
    val rangeTabs = when (lang) {
        "uz" -> listOf("1O", "3O", "Barchasi")
        "en" -> listOf("1M", "3M", "All")
        else -> listOf("1М", "3М", "Все")
    }

    GymCard {
        GymSectionTitle(
            title = sectionTitle,
            actionLabel = if (exerciseNames.size > 1) changeBtnLabel else null,
            onAction = if (exerciseNames.size > 1) ({ showExerciseSelectorSheet = true }) else null
        )

        if (selectedExerciseName.isNotBlank()) {
            GymOutlineButton(
                text = selectedExerciseName,
                onClick = { if (exerciseNames.isNotEmpty()) showExerciseSelectorSheet = true },
                fillWidth = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                metricTabs.forEachIndexed { idx, label ->
                    GymPillTab(
                        text = label,
                        selected = metricIndex == idx,
                        onClick = { metricIndex = idx }
                    )
                }
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rangeTabs.forEachIndexed { idx, label ->
                    GymPillTab(
                        text = label,
                        selected = rangeIndex == idx,
                        onClick = { rangeIndex = idx }
                    )
                }
            }
        }

        if (values.isEmpty()) {
            val emptyHint = if (selectedExerciseName.isBlank()) {
                when (lang) {
                    "uz" -> "Birinchi mashg'ulotni yakunlang va mashqlar bo'yicha o'sish grafiklarini kuzating."
                    "en" -> "Complete your first workout to unlock exercise progression charts."
                    else -> "Завершите первую тренировку, чтобы построить графики прогрессии по упражнениям."
                }
            } else {
                when (lang) {
                    "uz" -> "«$selectedExerciseName» bilan mashg'ulotni yakunlang."
                    "en" -> "Complete a workout with \"$selectedExerciseName\" in this period to plot progression."
                    else -> "Завершите тренировку с «$selectedExerciseName», чтобы построить график прогрессии."
                }
            }
            GymInnerWell {
                Text(
                    text = strings.noData,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = emptyHint,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        } else {
            val bestLabel = when (lang) {
                "uz" -> "Eng yaxshi"
                "en" -> "Best"
                else -> "Лучший"
            }
            val trendLabel = when (lang) {
                "uz" -> "O'zgarish"
                "en" -> "Trend"
                else -> "Динамика"
            }
            val startLabel = when (lang) {
                "uz" -> "Boshlang'ich"
                "en" -> "Start"
                else -> "Старт"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InnerMetricTile(
                    label = bestLabel,
                    value = "${formatCleanKg(currentMax)} ${strings.unitKg}",
                    valueColor = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                val sign = if (deltaPct >= 0) "+" else ""
                InnerMetricTile(
                    label = trendLabel,
                    value = "$sign$deltaPct%",
                    valueColor = AccentLime,
                    modifier = Modifier.weight(1f)
                )
                InnerMetricTile(
                    label = startLabel,
                    value = "${formatCleanKg(firstVal)} ${strings.unitKg}",
                    valueColor = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            GymLineChart(
                labels = samples.map { it.dateLabel },
                values = values,
                unitLabel = strings.unitKg
            )
        }
    }

    if (showExerciseSelectorSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showExerciseSelectorSheet = false },
            sheetState = sheetState,
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Выбрать упражнение",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                exerciseNames.forEach { name ->
                    val isSelected = name == selectedExerciseName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) AccentLimeSubtle else DarkSurfaceHigh)
                            .clickable {
                                selectedExerciseName = name
                                showExerciseSelectorSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = name,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) AccentLime else TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun InnerMetricTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceHigh)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = valueColor,
            style = TextStyle(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GymLineChart(
    labels: List<String>,
    values: List<Double>,
    unitLabel: String
) {
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = TextStyle(fontSize = 10.sp, color = TextMuted, fontFeatureSettings = "tnum")
    val pointStyle = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        fontFeatureSettings = "tnum"
    )

    val gridDividerColor = BorderDivider
    val dotBgColor = DarkBackground

    Column(modifier = Modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            val leftPad = 40.dp.toPx()
            val rightPad = 18.dp.toPx()
            val topPad = 24.dp.toPx()
            val bottomPad = 26.dp.toPx()

            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(10f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)

            val rawMin = values.minOrNull() ?: 0.0
            val rawMax = values.maxOrNull() ?: 100.0
            val span = (rawMax - rawMin).coerceAtLeast(10.0)
            val minVal = (rawMin - span * 0.15).coerceAtLeast(0.0)
            val maxVal = rawMax + span * 0.15
            val valRange = (maxVal - minVal).coerceAtLeast(1.0)

            val steps = 2
            for (i in 0..steps) {
                val frac = i / steps.toFloat()
                val y = topPad + chartH * (1f - frac)
                drawLine(
                    color = gridDividerColor,
                    start = Offset(leftPad, y),
                    end = Offset(leftPad + chartW, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
                val tickVal = minVal + valRange * frac
                val labelText = formatCleanKg(tickVal)
                val measured = textMeasurer.measure(labelText, axisStyle)
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(0f, y - measured.size.height / 2f)
                )
            }

            val coords = values.mapIndexed { idx, v ->
                val x = if (values.size <= 1) {
                    leftPad + chartW / 2f
                } else {
                    leftPad + (idx.toFloat() / (values.size - 1).toFloat()) * chartW
                }
                val normY = ((v - minVal) / valRange).toFloat().coerceIn(0f, 1f)
                val y = topPad + chartH * (1f - normY)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 0 until coords.size - 1) {
                        val p0 = coords[i]
                        val p1 = coords[i + 1]
                        val cp1 = Offset(p0.x + (p1.x - p0.x) / 2f, p0.y)
                        val cp2 = Offset(p0.x + (p1.x - p0.x) / 2f, p1.y)
                        cubicTo(cp1.x, cp1.y, cp2.x, cp2.y, p1.x, p1.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, topPad + chartH)
                    lineTo(coords.first().x, topPad + chartH)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(AccentLimeGlow, Color.Transparent),
                        startY = topPad,
                        endY = topPad + chartH
                    ),
                    style = Fill
                )
                drawPath(
                    path = linePath,
                    color = AccentLime,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            val step = if (coords.size > 6) (coords.size / 5).coerceAtLeast(1) else 1
            coords.forEachIndexed { idx, pt ->
                drawCircle(
                    color = dotBgColor,
                    radius = 5.5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = AccentLime,
                    radius = 3.8.dp.toPx(),
                    center = pt
                )
                if (idx % step == 0 || idx == coords.lastIndex) {
                    val vLabel = formatCleanKg(values[idx])
                    val measuredV = textMeasurer.measure(vLabel, pointStyle)
                    drawText(
                        textLayoutResult = measuredV,
                        topLeft = Offset(
                            (pt.x - measuredV.size.width / 2f).coerceIn(leftPad, size.width - measuredV.size.width),
                            (pt.y - measuredV.size.height - 6.dp.toPx()).coerceAtLeast(0f)
                        )
                    )
                    if (idx < labels.size) {
                        val dMeasured = textMeasurer.measure(labels[idx], axisStyle)
                        drawText(
                            textLayoutResult = dMeasured,
                            topLeft = Offset(
                                (pt.x - dMeasured.size.width / 2f).coerceIn(leftPad, size.width - dMeasured.size.width),
                                topPad + chartH + 6.dp.toPx()
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PersonalRecordsSectionCard(
    personalRecords: List<PersonalRecord>,
    workoutHistory: List<Workout>
) {
    val enriched = remember(personalRecords, workoutHistory) {
        val muscleLookup = mutableMapOf<String, String>()
        workoutHistory.forEach { w ->
            w.exercises.forEach { ex ->
                muscleLookup[ex.exerciseName.lowercase()] = mapMuscleBucket(ex.primaryMuscleGroup)
            }
        }
        personalRecords.map { pr ->
            EnrichedPrItem(
                pr = pr,
                muscleBucket = muscleLookup[pr.exerciseName.lowercase()] ?: "Другое"
            )
        }
    }

    val filterTabs = listOf("Все", "Грудь", "Спина", "Ноги", "Плечи", "Руки", "Пресс")
    var selectedFilter by remember { mutableStateOf("Все") }

    val filtered = remember(enriched, selectedFilter) {
        if (selectedFilter == "Все") enriched
        else enriched.filter { it.muscleBucket == selectedFilter }
    }

    GymCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GymSectionTitle(
                title = "Личные рекорды",
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AmberSubtle)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${filtered.size} PR",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = AmberWarm,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filterTabs.forEach { tab ->
                GymPillTab(
                    text = tab,
                    selected = selectedFilter == tab,
                    onClick = { selectedFilter = tab }
                )
            }
        }

        if (filtered.isEmpty()) {
            GymInnerWell {
                Text(
                    text = "Нет зафиксированных рекордов в этой категории",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                filtered.forEach { item ->
                    val pr = item.pr
                    val maxSetVol = if (pr.maxVolumeSetKg > 0.0) pr.maxVolumeSetKg else pr.weightKg * pr.reps
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DarkSurfaceHigh)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = pr.exerciseName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(AmberSubtle)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "PR · ${formatCleanKg(pr.weightKg)} кг",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AmberWarm,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PrStatMetric(
                                label = "Макс. вес",
                                value = "${formatCleanKg(pr.weightKg)} кг",
                                valueColor = AmberWarm,
                                modifier = Modifier.weight(1f)
                            )
                            PrStatMetric(
                                label = "Расчётный 1RM",
                                value = "${formatCleanKg(pr.e1rmKg)} кг",
                                valueColor = AccentLime,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            PrStatMetric(
                                label = "Объём сета",
                                value = "${formatCleanKg(maxSetVol)} кг",
                                valueColor = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            PrStatMetric(
                                label = "Повторения",
                                value = "${pr.reps} повт.",
                                valueColor = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrStatMetric(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = TextMuted
        )
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            color = valueColor,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
private fun WeeklyBalanceCard(
    muscleHypertrophySets: Map<String, Int>,
    workoutHistory: List<Workout>
) {
    var showAnatomyMap by remember { mutableStateOf(false) }

    val groups = remember(muscleHypertrophySets, workoutHistory) {
        val legSets = (muscleHypertrophySets["Квадрицепсы"] ?: 0) +
            (muscleHypertrophySets["Бицепс бедра"] ?: 0) +
            (muscleHypertrophySets["Ноги"] ?: 0)

        val nowMs = PlatformBridge.currentTimeMillis()
        val weekAgoMs = nowMs - 7L * 86_400_000L
        val absSets = workoutHistory
            .filter { it.startTimeEpochMs >= weekAgoMs }
            .flatMap { it.exercises }
            .filter { mapMuscleBucket(it.primaryMuscleGroup) == "Пресс" }
            .sumOf { ex -> ex.sets.count { it.isCompleted && it.type != "warmup" } }

        listOf(
            "Грудь" to (muscleHypertrophySets["Грудь"] ?: 0),
            "Спина" to (muscleHypertrophySets["Спина"] ?: 0),
            "Ноги" to legSets,
            "Плечи" to (muscleHypertrophySets["Плечи"] ?: 0),
            "Руки" to (muscleHypertrophySets["Руки"] ?: 0),
            "Пресс" to (muscleHypertrophySets["Пресс"] ?: absSets)
        )
    }

    GymCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Недельный баланс",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Text(
                    text = "Цель: 12–16 рабочих сетов на группу",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            GymOutlineButton(
                text = if (showAnatomyMap) "Скрыть карту" else "Карта мышц",
                onClick = { showAnatomyMap = !showAnatomyMap }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            groups.forEach { (group, sets) ->
                val statusText = when {
                    sets >= 12 -> "Оптимум"
                    sets > 0 -> "Поддержание"
                    else -> "Нет нагрузки"
                }
                val isOptimal = sets >= 12

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkSurfaceHigh)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = group,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = statusText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isOptimal) AccentLime else TextMuted
                            )
                        }
                        Text(
                            text = "$sets / 16",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isOptimal) AccentLime else TextPrimary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                    GymProgressBar(
                        progress = (sets / 16f).coerceIn(0f, 1f),
                        color = AccentLime
                    )
                }
            }
        }

        AnimatedVisibility(visible = showAnatomyMap) {
            InteractiveAnatomyHeatmap(weeklyMuscleVolumes = muscleHypertrophySets)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TonnageTrendCard(
    weeklyVolumeBars: List<Pair<String, Double>>,
    workoutHistory: List<Workout>
) {
    var modeIndex by remember { mutableIntStateOf(1) } // 0: weekly, 1: per workout

    val bars = remember(modeIndex, weeklyVolumeBars, workoutHistory) {
        if (modeIndex == 0) {
            weeklyVolumeBars.map { (label, vol) ->
                TonnageBarSample(
                    label = label,
                    subLabel = "",
                    volumeKg = vol
                )
            }
        } else {
            val tz = TimeZone.currentSystemDefault()
            workoutHistory
                .filter { it.isFinished && it.totalVolume > 0.0 }
                .sortedBy { it.startTimeEpochMs }
                .takeLast(5)
                .map { w ->
                    val d = Instant.fromEpochMilliseconds(w.startTimeEpochMs).toLocalDateTime(tz).date
                    val dLabel = "${d.dayOfMonth.toString().padStart(2, '0')}.${d.monthNumber.toString().padStart(2, '0')}"
                    val setsCount = w.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
                        .let { if (it > 0) it else w.completedSetsCount }
                    TonnageBarSample(
                        label = dLabel,
                        subLabel = "${setsCount} с.",
                        volumeKg = w.totalVolume
                    )
                }
        }
    }

    val totalVol = bars.sumOf { it.volumeKg }
    val avgVol = if (bars.isNotEmpty()) totalVol / bars.size else 0.0
    val peakVol = bars.maxOfOrNull { it.volumeKg } ?: 0.0

    val strings = LocalDudaStrings.current
    val lang = strings.languageCode.lowercase()
    val byWeeksLabel = when (lang) {
        "uz" -> "Haftalar bo'yicha"
        "en" -> "By Weeks"
        else -> "По неделям"
    }
    val bySessionsLabel = when (lang) {
        "uz" -> "Mashg'ulotlar bo'yicha"
        "en" -> "By Workouts"
        else -> "По тренировкам"
    }
    val totalLabel = when (lang) {
        "uz" -> "Jami"
        "en" -> "Total"
        else -> "Всего"
    }
    val avgLabel = when (lang) {
        "uz" -> "O'rtacha"
        "en" -> "Average"
        else -> "Средний"
    }
    val peakLabel = when (lang) {
        "uz" -> "Eng yuqori"
        "en" -> "Peak"
        else -> "Пик"
    }

    GymCard {
        GymSectionTitle(title = strings.volumeTonnage)

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GymPillTab(
                text = byWeeksLabel,
                selected = modeIndex == 0,
                onClick = { modeIndex = 0 }
            )
            GymPillTab(
                text = bySessionsLabel,
                selected = modeIndex == 1,
                onClick = { modeIndex = 1 }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            InnerMetricTile(
                label = totalLabel,
                value = formatTonsCompact(totalVol),
                valueColor = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            InnerMetricTile(
                label = avgLabel,
                value = formatTonsCompact(avgVol),
                valueColor = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            InnerMetricTile(
                label = peakLabel,
                value = formatTonsCompact(peakVol),
                valueColor = AccentLime,
                modifier = Modifier.weight(1f)
            )
        }

        if (bars.isEmpty() || bars.all { it.volumeKg <= 0.0 }) {
            GymInnerWell {
                Text(
                    text = strings.noData,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        } else {
            GymTonnageBarChart(samples = bars)
        }
    }
}

@Composable
private fun GymTonnageBarChart(samples: List<TonnageBarSample>) {
    val textMeasurer = rememberTextMeasurer()
    val axisStyle = TextStyle(fontSize = 10.sp, color = TextMuted, fontFeatureSettings = "tnum")
    val valStyle = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary,
        fontFeatureSettings = "tnum"
    )

    val gridDividerColor = BorderDivider

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        val leftPad = 48.dp.toPx()
        val topPad = 24.dp.toPx()
        val bottomPad = 36.dp.toPx()
        val chartW = (size.width - leftPad - 8.dp.toPx()).coerceAtLeast(10f)
        val chartH = (size.height - topPad - bottomPad).coerceAtLeast(10f)

        val maxVal = (samples.maxOfOrNull { it.volumeKg } ?: 1000.0).coerceAtLeast(100.0)
        val yCap = maxVal * 1.12

        for (i in 0..3) {
            val frac = i / 3f
            val y = topPad + chartH * (1f - frac)
            drawLine(
                color = gridDividerColor,
                start = Offset(leftPad, y),
                end = Offset(leftPad + chartW, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
            )
            val tick = round(yCap * frac).toInt()
            val m = textMeasurer.measure("$tick", axisStyle)
            drawText(
                textLayoutResult = m,
                topLeft = Offset(0f, y - m.size.height / 2f)
            )
        }

        val slotW = chartW / samples.size.coerceAtLeast(1)
        val barW = (slotW * 0.50f).coerceIn(18.dp.toPx(), 44.dp.toPx())

        samples.forEachIndexed { idx, sample ->
            val centerX = leftPad + idx * slotW + slotW / 2f
            val barLeft = centerX - barW / 2f
            val frac = (sample.volumeKg / yCap).toFloat().coerceIn(0.05f, 1f)
            val barH = chartH * frac
            val barTop = topPad + chartH - barH

            drawRoundRect(
                color = AccentLime,
                topLeft = Offset(barLeft, barTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
            )

            val topLabel = formatTonsCompact(sample.volumeKg)
            val topMeasured = textMeasurer.measure(topLabel, valStyle)
            drawText(
                textLayoutResult = topMeasured,
                topLeft = Offset(
                    centerX - topMeasured.size.width / 2f,
                    (barTop - topMeasured.size.height - 4.dp.toPx()).coerceAtLeast(0f)
                )
            )

            val xMeasured = textMeasurer.measure(sample.label, axisStyle)
            drawText(
                textLayoutResult = xMeasured,
                topLeft = Offset(centerX - xMeasured.size.width / 2f, topPad + chartH + 4.dp.toPx())
            )

            if (sample.subLabel.isNotBlank()) {
                val sMeasured = textMeasurer.measure(sample.subLabel, axisStyle)
                drawText(
                    textLayoutResult = sMeasured,
                    topLeft = Offset(centerX - sMeasured.size.width / 2f, topPad + chartH + 18.dp.toPx())
                )
            }
        }
    }
}

private data class StrengthExerciseStandard(
    val id: String,
    val nameRu: String,
    val nameUz: String,
    val nameEn: String,
    val aliases: List<String>,
    val thresholdsKg: List<Int>
) {
    fun localizedName(lang: String): String = when (lang.lowercase()) {
        "uz" -> nameUz
        "en" -> nameEn
        else -> nameRu
    }

    fun matches(exerciseName: String): Boolean {
        val candidateKey = SetHistoryCalculator.canonicalExerciseKey(exerciseName)
        if (candidateKey == SetHistoryCalculator.canonicalExerciseKey(nameEn) ||
            candidateKey == SetHistoryCalculator.canonicalExerciseKey(nameRu)
        ) {
            return true
        }
        val lower = exerciseName.lowercase()
        return aliases.any { lower.contains(it) }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun OneRepMaxAndStandardsCard(personalRecords: List<PersonalRecord>) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode.lowercase()

    val standardsCatalog = remember {
        listOf(
            StrengthExerciseStandard(
                id = "bench",
                nameRu = "Жим штанги лёжа",
                nameUz = "Yotgan holda shtanga siqish",
                nameEn = "Barbell Bench Press",
                aliases = listOf("bench press", "жим лёжа", "жим лежа", "жим штанги лёжа", "жим штанги лежа", "shtanga siqish"),
                thresholdsKg = listOf(50, 75, 100, 125, 155)
            ),
            StrengthExerciseStandard(
                id = "squat",
                nameRu = "Приседания со штангой",
                nameUz = "Shtanga bilan o'tirib-turish",
                nameEn = "Barbell Squat",
                aliases = listOf("barbell squat", "back squat", "squat", "присед", "o'tirib-turish"),
                thresholdsKg = listOf(65, 95, 130, 165, 200)
            ),
            StrengthExerciseStandard(
                id = "deadlift",
                nameRu = "Становая тяга",
                nameUz = "Stanovaya tortish",
                nameEn = "Barbell Deadlift",
                aliases = listOf("deadlift", "становая", "stanovaya"),
                thresholdsKg = listOf(80, 115, 155, 195, 235)
            ),
            StrengthExerciseStandard(
                id = "ohp",
                nameRu = "Армейский жим стоя",
                nameUz = "Tik turib shtanga siqish",
                nameEn = "Overhead Press",
                aliases = listOf("overhead press", "military press", "shoulder press", "жим стоя", "армейский жим"),
                thresholdsKg = listOf(35, 50, 68, 88, 110)
            ),
            StrengthExerciseStandard(
                id = "row",
                nameRu = "Тяга штанги в наклоне",
                nameUz = "Egilib shtanga tortish",
                nameEn = "Barbell Bent Over Row",
                aliases = listOf("bent over row", "barbell row", "тяга штанги в наклоне", "egilib shtanga"),
                thresholdsKg = listOf(45, 68, 92, 115, 140)
            )
        )
    }

    var selectedStandard by remember { mutableStateOf(standardsCatalog.first()) }
    var showStandardSheet by remember { mutableStateOf(false) }

    val matchingPr = remember(selectedStandard, personalRecords) {
        personalRecords
            .filter { selectedStandard.matches(it.exerciseName) && it.weightKg > 0.0 && it.reps > 0 }
            .maxByOrNull { it.e1rmKg.takeIf { e -> e > 0.0 } ?: it.weightKg }
    }

    var weightText by remember(selectedStandard.id, matchingPr?.exerciseId, matchingPr?.weightKg) {
        mutableStateOf(
            matchingPr?.let { formatCleanKg(it.weightKg) } ?: ""
        )
    }
    var repsText by remember(selectedStandard.id, matchingPr?.exerciseId, matchingPr?.reps) {
        mutableStateOf(
            matchingPr?.let { it.reps.coerceAtLeast(1).toString() } ?: ""
        )
    }
    var useBrzycki by remember { mutableStateOf(true) }

    val wKg = weightText.replace(",", ".").toDoubleOrNull()?.takeIf { it > 0.0 }?.coerceIn(1.0, 600.0)
    val reps = repsText.toIntOrNull()?.takeIf { it > 0 }?.coerceIn(1, 30)
    val hasValidInput = wKg != null && reps != null

    val brzycki1RM = if (!hasValidInput) 0.0 else if (reps!! == 1) wKg!! else if (reps >= 37) wKg!! * 2.0 else wKg!! * 36.0 / (37.0 - reps)
    val epley1RM = if (!hasValidInput) 0.0 else if (reps!! == 1) wKg!! else wKg!! * (1.0 + reps / 30.0)
    val primary1RM = round((if (useBrzycki) brzycki1RM else epley1RM) * 10.0) / 10.0
    val compare1RM = round((if (useBrzycki) epley1RM else brzycki1RM) * 10.0) / 10.0

    val calcTitle = when (lang) {
        "uz" -> "1TM Kalkulyatori"
        "en" -> "1RM Calculator"
        else -> "Калькулятор 1RM"
    }
    val exerciseActionLabel = when (lang) {
        "uz" -> "Mashq"
        "en" -> "Exercise"
        else -> "Упражнение"
    }
    val enterValuesHint = when (lang) {
        "uz" -> "1TM va standartlarni hisoblash uchun vazn hamda takrorlarni kiriting"
        "en" -> "Enter barbell weight and reps to calculate your 1RM and strength tier"
        else -> "Введите рабочий вес и повторения для расчёта 1RM и уровня силы"
    }
    val workingPctTitle = when (lang) {
        "uz" -> "Ishchi foizlar"
        "en" -> "Working Percentages"
        else -> "Рабочие проценты"
    }
    val standardsTitle = when (lang) {
        "uz" -> "Kuch standartlari"
        "en" -> "Strength Standards"
        else -> "Силовые стандарты"
    }

    GymCard {
        GymSectionTitle(
            title = calcTitle,
            actionLabel = exerciseActionLabel,
            onAction = { showStandardSheet = true }
        )

        GymOutlineButton(
            text = selectedStandard.localizedName(lang),
            onClick = { showStandardSheet = true },
            fillWidth = true
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            GymLabeledField(
                label = strings.workoutColWeightKg,
                value = weightText,
                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                placeholder = "—",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            GymLabeledField(
                label = strings.workoutColRepsLabel,
                value = repsText,
                onValueChange = { repsText = it.filter { c -> c.isDigit() } },
                placeholder = "—",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GymPillTab(
                text = "Brzycki",
                selected = useBrzycki,
                onClick = { useBrzycki = true }
            )
            GymPillTab(
                text = "Epley",
                selected = !useBrzycki,
                onClick = { useBrzycki = false }
            )
        }

        GymInnerWell {
            Text(
                text = strings.progressE1rm.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (hasValidInput) "${formatCleanKg(primary1RM)} ${strings.unitKg}" else "—",
                fontSize = 36.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp,
                color = if (hasValidInput) AccentLime else TextMuted,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (!hasValidInput) {
                    enterValuesHint
                } else if (useBrzycki) {
                    "Epley: ${formatCleanKg(compare1RM)} ${strings.unitKg}"
                } else {
                    "Brzycki: ${formatCleanKg(compare1RM)} ${strings.unitKg}"
                },
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        if (hasValidInput) {
            Text(
                text = workingPctTitle,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(50, 60, 70, 80, 90).forEach { pct ->
                    val targetKg = round((primary1RM * (pct / 100.0)) * 10.0) / 10.0
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(DarkSurfaceHigh)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "$pct%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                        Text(
                            text = "${formatCleanKg(targetKg)} ${strings.unitKg}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }
            }
        }

        GymDivider()

        Text(
            text = standardsTitle,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )

        val levels = listOf("Beginner", "Novice", "Intermediate", "Advanced", "Elite")
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (rowIdx in levels.indices step 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StrengthStandardCell(
                        levelName = levels[rowIdx],
                        thresholdKg = selectedStandard.thresholdsKg[rowIdx],
                        achieved = hasValidInput && primary1RM >= selectedStandard.thresholdsKg[rowIdx],
                        modifier = Modifier.weight(1f)
                    )
                    if (rowIdx + 1 < levels.size) {
                        StrengthStandardCell(
                            levelName = levels[rowIdx + 1],
                            thresholdKg = selectedStandard.thresholdsKg[rowIdx + 1],
                            achieved = hasValidInput && primary1RM >= selectedStandard.thresholdsKg[rowIdx + 1],
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }

    if (showStandardSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showStandardSheet = false },
            sheetState = sheetState,
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.exercisePickTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                standardsCatalog.forEach { std ->
                    val isSelected = std.id == selectedStandard.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) AccentLimeSubtle else DarkSurfaceHigh)
                            .clickable {
                                selectedStandard = std
                                showStandardSheet = false
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = std.localizedName(lang),
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) AccentLime else TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun StrengthStandardCell(
    levelName: String,
    thresholdKg: Int,
    achieved: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (achieved) AccentLimeSubtle else DarkSurfaceHigh)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = levelName,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (achieved) AccentLime else TextSecondary
            )
            Text(
                text = "$thresholdKg кг",
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = if (achieved) AccentLime else TextPrimary,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(if (achieved) AccentLime else DarkSurfaceElevated)
        )
    }
}

private fun mapMuscleBucket(raw: String): String {
    return when (raw.lowercase()) {
        "chest", "грудь" -> "Грудь"
        "back", "lats", "traps", "спина" -> "Спина"
        "quads", "hamstrings", "glutes", "calves", "legs", "ноги" -> "Ноги"
        "shoulders", "delts", "плечи" -> "Плечи"
        "biceps", "triceps", "forearms", "arms", "руки" -> "Руки"
        "abs", "core", "obliques", "пресс" -> "Пресс"
        else -> "Другое"
    }
}

private fun formatTonsCompact(kg: Double): String {
    return if (kg >= 1000.0) {
        val tons = round((kg / 1000.0) * 10.0) / 10.0
        "${tons} т"
    } else {
        "${round(kg).toInt()} кг"
    }
}

private fun formatCleanKg(value: Double): String {
    val r = round(value * 10.0) / 10.0
    return if (r % 1.0 == 0.0) r.toInt().toString() else r.toString()
}
