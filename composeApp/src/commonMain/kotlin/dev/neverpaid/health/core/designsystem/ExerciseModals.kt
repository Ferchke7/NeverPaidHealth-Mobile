package dev.neverpaid.health.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.math.SimpleWorkoutMath
import dev.neverpaid.health.core.math.StrengthCalculator
import dev.neverpaid.health.domain.model.Exercise
import dev.neverpaid.health.domain.model.Workout

val muscleFilterOptions = listOf(
    "all" to "Все",
    "chest" to "Грудь",
    "back" to "Спина",
    "legs" to "Ноги",
    "shoulders" to "Плечи",
    "arms" to "Руки",
    "forearms" to "Предплечья",
    "core" to "Пресс",
    "cardio" to "Кардио"
)

fun localizedMuscleFilterOptions(lang: String): List<Pair<String, String>> = when (lang.lowercase()) {
    "uz" -> listOf(
        "all" to "Barchasi",
        "chest" to "Ko'krak",
        "back" to "Orqa",
        "legs" to "Oyoqlar",
        "shoulders" to "Yelkalar",
        "arms" to "Qo'llar",
        "forearms" to "Bilak",
        "core" to "Press",
        "cardio" to "Kardio"
    )
    "en" -> listOf(
        "all" to "All",
        "chest" to "Chest",
        "back" to "Back",
        "legs" to "Legs",
        "shoulders" to "Shoulders",
        "arms" to "Arms",
        "forearms" to "Forearms",
        "core" to "Core",
        "cardio" to "Cardio"
    )
    else -> muscleFilterOptions
}

fun localizeMuscleName(muscle: String, lang: String = "ru"): String = when (lang.lowercase()) {
    "uz" -> when (muscle.lowercase()) {
        "chest" -> "Ko'krak"
        "back", "lats", "traps" -> "Orqa"
        "legs", "quads", "quadriceps", "hamstrings", "glutes", "calves" -> "Oyoqlar"
        "shoulders" -> "Yelkalar"
        "arms", "biceps", "triceps" -> "Qo'llar"
        "forearms" -> "Bilak"
        "core", "abs" -> "Press"
        "cardio" -> "Kardio"
        "full_body" -> "Butun tana"
        else -> muscle
    }
    "en" -> when (muscle.lowercase()) {
        "chest" -> "Chest"
        "back", "lats", "traps" -> "Back"
        "legs", "quads", "quadriceps", "hamstrings", "glutes", "calves" -> "Legs"
        "shoulders" -> "Shoulders"
        "arms", "biceps", "triceps" -> "Arms"
        "forearms" -> "Forearms"
        "core", "abs" -> "Core"
        "cardio" -> "Cardio"
        "full_body" -> "Full Body"
        else -> muscle
    }
    else -> when (muscle.lowercase()) {
        "chest" -> "Грудь"
        "back", "lats", "traps" -> "Спина"
        "legs", "quads", "quadriceps", "hamstrings", "glutes", "calves" -> "Ноги"
        "shoulders" -> "Плечи"
        "arms", "biceps", "triceps" -> "Руки"
        "forearms" -> "Предплечья"
        "core", "abs" -> "Пресс"
        "cardio" -> "Кардио"
        "full_body" -> "Всё тело"
        else -> muscle
    }
}

fun localizeEquipmentName(equipment: String, lang: String = "ru"): String = when (lang.lowercase()) {
    "uz" -> when (equipment.lowercase()) {
        "barbell" -> "Shtanga"
        "dumbbell" -> "Gantellar"
        "machine", "smith_machine" -> "Trenajyor"
        "cable" -> "Blok / Krossover"
        "bodyweight" -> "O'z vazni"
        "kettlebell" -> "Tosh (girya)"
        "band" -> "Rezina"
        "cardio" -> "Kardio"
        "other" -> "Boshqa"
        else -> equipment
    }
    "en" -> when (equipment.lowercase()) {
        "barbell" -> "Barbell"
        "dumbbell" -> "Dumbbell"
        "machine", "smith_machine" -> "Machine"
        "cable" -> "Cable"
        "bodyweight" -> "Bodyweight"
        "kettlebell" -> "Kettlebell"
        "band" -> "Band"
        "cardio" -> "Cardio"
        "other" -> "Other"
        else -> equipment
    }
    else -> when (equipment.lowercase()) {
        "barbell" -> "Штанга"
        "dumbbell" -> "Гантели"
        "machine", "smith_machine" -> "Тренажёр"
        "cable" -> "Блок / Кроссовер"
        "bodyweight" -> "Свой вес"
        "kettlebell" -> "Гиря"
        "band" -> "Резина"
        "cardio" -> "Кардио"
        "other" -> "Другое"
        else -> equipment
    }
}

fun exerciseSearchKeywords(name: String, muscle: String = "", equipment: String = ""): String {
    val lower = name.lowercase()
    val extras = buildString {
        if ("bench press" in lower) append(" жим лежа жим штанги yotib shtanga siqish")
        if ("incline" in lower) append(" наклон qiya")
        if ("deadlift" in lower) append(" становая тяга румынская тяга")
        if ("squat" in lower) append(" присед приседания o'tirish")
        if ("row" in lower) append(" тяга в наклоне тяга блока гребля tortish")
        if ("pull up" in lower || "pull-up" in lower || "pulldown" in lower) append(" подтягивания тяга верхнего блока tortilish")
        if ("press" in lower) append(" жим siqish")
        if ("curl" in lower) append(" бицепс подъем на бицепс bitseps")
        if ("pushdown" in lower || "tricep" in lower || "dip" in lower) append(" трицепс брусья отжимания tritseps")
        if ("lateral raise" in lower || "shoulder" in lower || "overhead" in lower) append(" плечи махи армейский жим yelka")
        if ("treadmill" in lower || "run" in lower) append(" бег дорожка yugurish")
        if ("cycl" in lower || "bike" in lower) append(" велотренажер велосипед velo")
        if ("jump rope" in lower) append(" скакалка arqon")
        if ("walk" in lower) append(" ходьба yurish")
        if ("stretch" in lower || "mobility" in lower) append(" растяжка мобилити cho'zilish")
        if ("plank" in lower) append(" планка planka")
        if ("wrist" in lower || "forearm" in lower || "farmer" in lower || "plate pinch" in lower || "finger curl" in lower) {
            append(" forearm forearms wrist grip предплечье предплечья запястье кисть хват bilak")
        }
    }
    return buildString {
        append(lower).append(' ')
        append(localizeMuscleName(muscle, "ru").lowercase()).append(' ')
        append(localizeMuscleName(muscle, "uz").lowercase()).append(' ')
        append(localizeMuscleName(muscle, "en").lowercase()).append(' ')
        append(localizeEquipmentName(equipment, "ru").lowercase()).append(' ')
        append(localizeEquipmentName(equipment, "uz").lowercase()).append(' ')
        append(extras)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerBottomSheet(
    exercises: List<Exercise>,
    title: String = "",
    onSelectExercise: (Exercise) -> Unit,
    onInspectExercise: ((Exercise) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode
    val effectiveTitle = title.ifBlank { strings.exercisePickTitle }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("all") }

    val filtered = remember(exercises, searchQuery, selectedMuscle) {
        val q = searchQuery.trim().lowercase()
        exercises.filter { ex ->
            val m = ex.primaryMuscle.lowercase()
            val matchesMuscle = selectedMuscle == "all" ||
                m == selectedMuscle ||
                (selectedMuscle == "arms" && m in listOf("arms", "biceps", "triceps", "forearms")) ||
                (selectedMuscle == "legs" && m in listOf("legs", "quads", "quadriceps", "hamstrings", "glutes", "calves")) ||
                (selectedMuscle == "cardio" && (m == "cardio" || SimpleWorkoutMath.isCardioExercise(ex.name, ex.measurementType)))
            val matchesSearch = q.isEmpty() ||
                exerciseSearchKeywords(ex.name, ex.primaryMuscle, ex.equipment).contains(q)
            matchesMuscle && matchesSearch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderLilacStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = effectiveTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = strings.commonClose, tint = TextSecondary)
                }
            }

            GymTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = strings.exerciseSearchPlaceholder,
                singleLine = true
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(localizedMuscleFilterOptions(lang), key = { it.first }) { (key, label) ->
                    GymPillTab(
                        text = label,
                        selected = selectedMuscle == key,
                        onClick = { selectedMuscle = key }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(filtered, key = { idx, ex -> "${ex.id}_$idx" }) { _, exercise ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(RoyalWell)
                            .border(1.dp, BorderLilac, RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectExercise(exercise)
                                onDismiss()
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExerciseThumbnail(
                                exerciseName = exercise.name,
                                sourceId = exercise.sourceId,
                                exerciseId = exercise.id,
                                fallbackMuscle = exercise.primaryMuscle,
                                size = ExerciseThumbnailSize.MD,
                                onClick = if (onInspectExercise != null) {
                                    { onInspectExercise(exercise) }
                                } else null
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = exercise.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${localizeMuscleName(exercise.primaryMuscle, lang)} · ${localizeEquipmentName(exercise.equipment, lang)}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (onInspectExercise != null) {
                                IconButton(
                                    onClick = { onInspectExercise(exercise) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = strings.exerciseTechniqueLabel,
                                        tint = TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(CtaBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = strings.exerciseAddToWorkout,
                                    tint = CtaFg,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExerciseInfoBottomSheet(
    exercise: Exercise,
    onStartWithExercise: ((Exercise) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode

    val instructionsList = remember(exercise, lang) {
        if (exercise.instructions.isNotBlank()) {
            exercise.instructions.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            when (lang) {
                "uz" -> listOf(
                    "Gavdani mahkam tuting, kuraklarni birlashtiring va oyoqlar bilan mustahkam tayanch hosil qiling.",
                    "Pastga tushirish fazasini nazorat ostida (2–3 soniya) mushakni to'liq cho'zgan holda bajaring.",
                    "Nafas chiqarishda silkinishsiz kuchli ko'tarish harakatini bajaring."
                )
                "en" -> listOf(
                    "Brace your core, retract your shoulder blades, and plant your feet firmly.",
                    "Control the eccentric phase (2–3 seconds) through a full range of motion.",
                    "Exhale and drive smoothly through the concentric phase without momentum."
                )
                else -> listOf(
                    "Зафиксируйте корпус, сведите лопатки и создайте жёсткую опору стопами.",
                    "Выполняйте негативную фазу подконтрольно (2–3 секунды) с полным растяжением целевой мышцы.",
                    "На выдохе мощно выполните концентрическую фазу без рывков и читинга."
                )
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderLilacStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = exercise.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(SurfaceLilac)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = localizeMuscleName(exercise.primaryMuscle, lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = VioletInk
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(RoyalWell)
                                .border(1.dp, BorderLilac, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = localizeEquipmentName(exercise.equipment, lang),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(RoyalWell)
                                .border(1.dp, BorderLilac, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            val catLabel = when (lang) {
                                "uz" -> if (exercise.category == "isolation") "Izolyatsiya" else "Baza"
                                "en" -> if (exercise.category == "isolation") "Isolation" else "Compound"
                                else -> if (exercise.category == "isolation") "Изоляция" else "База"
                            }
                            Text(
                                text = catLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSoft
                            )
                        }
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = strings.commonClose, tint = TextSecondary)
                }
            }

            AnimatedExerciseFramesCard(
                exerciseName = exercise.name,
                sourceId = exercise.sourceId,
                exerciseId = exercise.id,
                primaryMuscle = exercise.primaryMuscle,
                lang = lang
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GymKicker(text = strings.exerciseTechniqueLabel)

                instructionsList.forEachIndexed { idx, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalWell)
                            .border(1.dp, BorderLilac, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(VioletPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = InkWhite
                            )
                        }
                        Text(
                            text = step,
                            fontSize = 14.sp,
                            color = TextPrimary,
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (onStartWithExercise != null) {
                PrimaryAthleticButton(
                    text = strings.exerciseAddToWorkout,
                    onClick = {
                        onStartWithExercise(exercise)
                        onDismiss()
                    },
                    icon = Icons.Default.FitnessCenter
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutSummaryBottomSheet(
    workout: Workout,
    onDismiss: () -> Unit
) {
    val strings = LocalDudaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val durationMinutes = (workout.durationSeconds / 60).coerceAtLeast(1)
    val completedSetsCount = workout.exercises.sumOf { ex -> ex.sets.count { it.isCompleted } }
    val tonsFormatted = ((workout.totalVolume / 100.0).toInt() / 10.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(BorderLilacStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Royal Violet Receipt Hero Header + Overlapping Emerald Checkmark (Figma E-Wallet Receipt Card)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(RoyalHeroBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.summaryReceiptTitle.uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        color = HeroMuted
                    )
                }
                Box(
                    modifier = Modifier
                        .offset(y = (-28).dp)
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(EmeraldSuccess)
                        .border(4.dp, SurfaceWhite, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = InkWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.offset(y = (-14).dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = workout.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(EmeraldBg)
                        .border(1.dp, EmeraldBorder, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "✓ ${strings.summaryAutoSavedBadge}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDark
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(RoyalWell)
                    .border(1.dp, BorderLilac, RoundedCornerShape(20.dp))
                    .padding(vertical = 16.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatCounter(
                    title = strings.summaryDurationLabel,
                    value = "$durationMinutes",
                    unit = strings.unitMin,
                    accentColor = TextPrimary
                )
                StatCounter(
                    title = strings.volumeTonnage,
                    value = if (workout.totalVolume >= 1000) "$tonsFormatted" else StrengthCalculator.formatVolume(workout.totalVolume),
                    unit = if (workout.totalVolume >= 1000) strings.summaryTonsUnit else strings.unitKg,
                    accentColor = VioletInk
                )
                StatCounter(
                    title = strings.dashboardSetsShort,
                    value = "$completedSetsCount",
                    unit = "",
                    accentColor = EmeraldInk
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                workout.exercises.forEach { ex ->
                    val isCardio = SimpleWorkoutMath.isCardioExercise(ex.exerciseName, ex.measurementType)
                    val isDurationOnly = ex.measurementType in setOf("duration", "time_only")
                    val bestSet = ex.sets.filter { it.isCompleted }.maxByOrNull {
                        if (isCardio || isDurationOnly) (it.durationSeconds ?: it.reps).toDouble()
                        else it.weightKg * (1 + it.reps / 30.0)
                    } ?: ex.sets.firstOrNull()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(RoyalWell)
                            .border(1.dp, BorderLilac, RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ex.sets.size}× ${ex.exercise.name}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (bestSet != null) {
                            val summaryText = when {
                                isDurationOnly -> {
                                    val secs = bestSet.durationSeconds ?: bestSet.reps
                                    "$secs ${strings.unitSec}"
                                }
                                isCardio -> {
                                    val km = if ((bestSet.distanceMeters ?: 0.0) > 0.0) (bestSet.distanceMeters ?: 0.0) / 1000.0 else bestSet.weightKg
                                    val mins = if ((bestSet.durationSeconds ?: 0) > 0) (bestSet.durationSeconds ?: 0) / 60 else bestSet.reps
                                    if (km > 0.0) "$km ${strings.unitKm} · $mins ${strings.unitMin}" else "$mins ${strings.unitMin}"
                                }
                                else -> {
                                    val wStr = bestSet.weightKg.toString().removeSuffix(".0")
                                    "$wStr ${strings.unitKg} × ${bestSet.reps}"
                                }
                            }
                            Text(
                                text = summaryText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = VioletInk
                            )
                        }
                    }
                }
            }

            GymPrimaryButton(
                text = strings.done,
                onClick = onDismiss,
                fillWidth = true
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
