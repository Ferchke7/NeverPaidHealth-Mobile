package dev.neverpaid.health.features.nutrition

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.neverpaid.health.core.designsystem.AccentLime
import dev.neverpaid.health.core.designsystem.AccentLimeSubtle
import dev.neverpaid.health.core.designsystem.AmberWarm
import dev.neverpaid.health.core.designsystem.BorderHighlight
import dev.neverpaid.health.core.designsystem.CrimsonRed
import dev.neverpaid.health.core.designsystem.DarkBackground
import dev.neverpaid.health.core.designsystem.DarkSurface
import dev.neverpaid.health.core.designsystem.DarkSurfaceElevated
import dev.neverpaid.health.core.designsystem.DarkSurfaceHigh
import dev.neverpaid.health.core.designsystem.GymCard
import dev.neverpaid.health.core.designsystem.GymInkOnLight
import dev.neverpaid.health.core.designsystem.GymInnerWell
import dev.neverpaid.health.core.designsystem.GymKicker
import dev.neverpaid.health.core.designsystem.GymLabeledField
import dev.neverpaid.health.core.designsystem.GymLoadingCard
import dev.neverpaid.health.core.designsystem.GymOutlineButton
import dev.neverpaid.health.core.designsystem.GymPillTab
import dev.neverpaid.health.core.designsystem.GymPrimaryButton
import dev.neverpaid.health.core.designsystem.GymProgressBar
import dev.neverpaid.health.core.designsystem.GymSectionTitle
import dev.neverpaid.health.core.designsystem.GymWell
import dev.neverpaid.health.core.designsystem.InfoAccent
import dev.neverpaid.health.core.designsystem.TextMuted
import dev.neverpaid.health.core.designsystem.TextPrimary
import dev.neverpaid.health.core.designsystem.TextSecondary
import dev.neverpaid.health.core.designsystem.rememberBase64ImageBitmap
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.mvi.CollectEffect
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.core.platform.rememberImagePickerLauncher
import dev.neverpaid.health.core.storage.DudaLocalStorage
import dev.neverpaid.health.domain.model.FastingSession
import dev.neverpaid.health.domain.model.MealLog
import kotlinx.datetime.Clock
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt

private enum class FoodInputMode {
    NONE,
    PHOTO,
    TEXT,
    MANUAL
}

private fun mealTypeOptionsFor(lang: String): List<Pair<String, String>> = when (lang.lowercase()) {
    "uz" -> listOf(
        "breakfast" to "Nonushta",
        "lunch" to "Tushlik",
        "dinner" to "Kechki ovqat",
        "snack" to "Tamaddi"
    )
    "en" -> listOf(
        "breakfast" to "Breakfast",
        "lunch" to "Lunch",
        "dinner" to "Dinner",
        "snack" to "Snack"
    )
    else -> listOf(
        "breakfast" to "Завтрак",
        "lunch" to "Обед",
        "dinner" to "Ужин",
        "snack" to "Перекус"
    )
}

private fun quickFoodPromptsFor(lang: String): List<String> = when (lang.lowercase()) {
    "uz" -> listOf(
        "Tovuq filesi 200g va guruch 150g",
        "Suli bo'tqasi 80g banan va protein bilan",
        "Mol go'shtli palov 300g va salat",
        "Tvorog 5% 200g yong'oq bilan"
    )
    "en" -> listOf(
        "Chicken breast 200g with rice 150g",
        "Oatmeal 80g with banana and whey",
        "Beef pilaf 300g and fresh salad",
        "Cottage cheese 5% 200g with nuts"
    )
    else -> listOf(
        "Куриная грудка 200г с рисом 150г",
        "Овсянка 80г с бананом и протеином",
        "Плов с говядиной 300г и салат",
        "Творог 5% 200г с орехами"
    )
}

@Composable
fun NutritionRoute(
    viewModel: NutritionViewModel,
    onNavigateToProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CollectEffect(viewModel.effect) { effect ->
        when (effect) {
            is NutritionUiEffect.ShowToast -> PlatformBridge.showToast(effect.message)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground
    ) { innerPadding ->
        NutritionScreen(
            state = state,
            onAction = viewModel::onAction,
            onNavigateToProfile = onNavigateToProfile,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    state: NutritionUiState,
    onAction: (NutritionUiAction) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalDudaStrings.current
    val lang = strings.languageCode.lowercase()
    val tz = remember { TimeZone.currentSystemDefault() }
    val todayStr = remember { Clock.System.now().toLocalDateTime(tz).date.toString() }
    val mealTypeOptions = remember(lang) { mealTypeOptionsFor(lang) }
    val quickPrompts = remember(lang) { quickFoodPromptsFor(lang) }

    val pickPhoto = rememberImagePickerLauncher { base64, _ ->
        onAction(NutritionUiAction.OnPhotoPicked(base64))
    }

    var inputMode by remember { mutableStateOf(FoodInputMode.NONE) }
    var draftPortionGrams by remember { mutableStateOf("100") }
    var basePortionGrams by remember { mutableStateOf(100.0) }
    var baseCalories by remember { mutableStateOf(0.0) }
    var baseProtein by remember { mutableStateOf(0.0) }
    var baseCarbs by remember { mutableStateOf(0.0) }
    var baseFats by remember { mutableStateOf(0.0) }

    var isFoodCatalogSheetOpen by remember { mutableStateOf(false) }
    var showWaterResetConfirm by remember { mutableStateOf(false) }
    var activeFastingSession by remember { mutableStateOf(DudaLocalStorage.getFastingSession()) }
    var showFastingWidget by remember { mutableStateOf(activeFastingSession != null) }

    LaunchedEffect(state.aiAnalysisPreview) {
        val preview = state.aiAnalysisPreview
        if (preview != null) {
            val estGrams = parseItemsGrams(preview.foodItems.map { it.portion }) ?: 200.0
            draftPortionGrams = estGrams.roundToInt().toString()
            basePortionGrams = estGrams
            baseCalories = preview.totalCalories.toDouble()
            baseProtein = preview.proteinG
            baseCarbs = preview.carbsG
            baseFats = preview.fatG
        }
    }

    val isOverTarget = state.totalCalories > state.targetCalories && state.targetCalories > 0
    val caloriesProgress = (state.totalCalories.toFloat() / state.targetCalories.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val proteinProgress = (state.totalProtein.toFloat() / state.targetProtein.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val carbsProgress = (state.totalCarbs.toFloat() / state.targetCarbs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val fatsProgress = (state.totalFats.toFloat() / state.targetFats.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val waterProgress = (state.waterMl.toFloat() / state.targetWaterMl.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    if (isFoodCatalogSheetOpen) {
        FoodDatabaseBottomSheet(
            isOpen = true,
            onDismiss = { isFoodCatalogSheetOpen = false },
            onFoodSelected = { name, cal, prot, carb, fat ->
                onAction(NutritionUiAction.OnLogCatalogFood(name, cal, prot, carb, fat))
                isFoodCatalogSheetOpen = false
            }
        )
    }

    if (state.isLoading && state.meals.isEmpty() && state.totalCalories == 0) {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "loading") {
                GymLoadingCard(
                    title = strings.pageTitleNutrition,
                    hint = strings.stateLoadingHint
                )
            }
        }
        return
    }

    val prevDayLabel = when (lang) {
        "uz" -> "← Oldingi"
        "en" -> "← Prev"
        else -> "← Назад"
    }
    val todayLabel = when (lang) {
        "uz" -> "Bugun"
        "en" -> "Today"
        else -> "Сегодня"
    }
    val nextDayLabel = when (lang) {
        "uz" -> "Keyingi →"
        "en" -> "Next →"
        else -> "Вперёд →"
    }
    val fastingPillLabel = when (lang) {
        "uz" -> "Ochlik 16/8"
        "en" -> "Fasting 16/8"
        else -> "Голодание 16/8"
    }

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
        // Compact Date & Fasting Strip
        item(key = "date_nav_block", contentType = "date_nav") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = formatFullDateWithWeekday(state.selectedDate, lang),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item(key = "prev_day") {
                        GymPillTab(
                            text = prevDayLabel,
                            selected = false,
                            onClick = { onAction(NutritionUiAction.OnShiftDateDays(-1)) }
                        )
                    }
                    item(key = "today") {
                        GymPillTab(
                            text = todayLabel,
                            selected = state.selectedDate == todayStr || state.selectedDate.isBlank(),
                            onClick = { onAction(NutritionUiAction.OnSelectDate(todayStr)) }
                        )
                    }
                    item(key = "next_day") {
                        GymPillTab(
                            text = nextDayLabel,
                            selected = false,
                            onClick = { onAction(NutritionUiAction.OnShiftDateDays(1)) }
                        )
                    }
                    item(key = "fasting_toggle") {
                        GymPillTab(
                            text = fastingPillLabel,
                            selected = showFastingWidget || activeFastingSession != null,
                            onClick = { showFastingWidget = !showFastingWidget }
                        )
                    }
                }
            }
        }

        // Single Clean Daily Calorie & Macro Summary Card
        item(key = "daily_balance_card", contentType = "balance") {
            val deltaKcal = state.targetCalories - state.totalCalories
            val statusBadgeText = if (isOverTarget) {
                strings.nutritionOverTargetFormat.replace("%d", formatSpacedInt(-deltaKcal))
            } else {
                "${strings.nutritionLeftKcal}: ${formatSpacedInt(deltaKcal.coerceAtLeast(0))} ${strings.unitKcal}"
            }
            val statusBadgeBg = if (isOverTarget) CrimsonRed.copy(alpha = 0.14f) else AccentLimeSubtle
            val statusBadgeFg = if (isOverTarget) CrimsonRed else AccentLime

            GymCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.nutritionEatenLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(statusBadgeBg)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = statusBadgeText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusBadgeFg,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToProfile),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatSpacedInt(state.totalCalories),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1.2).sp,
                        color = if (isOverTarget) CrimsonRed else TextPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = strings.nutritionOfTargetFormat.replace("%d", formatSpacedInt(state.targetCalories)),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                GymProgressBar(
                    progress = caloriesProgress,
                    heightDp = 8,
                    color = if (isOverTarget) CrimsonRed else AccentLime
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MacroSummaryTile(
                        label = strings.nutritionProtein,
                        current = state.totalProtein,
                        target = state.targetProtein,
                        unitGram = strings.unitGramShort,
                        progress = proteinProgress,
                        barColor = AccentLime,
                        modifier = Modifier.weight(1f)
                    )
                    MacroSummaryTile(
                        label = strings.nutritionFats,
                        current = state.totalFats,
                        target = state.targetFats,
                        unitGram = strings.unitGramShort,
                        progress = fatsProgress,
                        barColor = AmberWarm,
                        modifier = Modifier.weight(1f)
                    )
                    MacroSummaryTile(
                        label = strings.nutritionCarbs,
                        current = state.totalCarbs,
                        target = state.targetCarbs,
                        unitGram = strings.unitGramShort,
                        progress = carbsProgress,
                        barColor = InfoAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Toggleable Fasting Tracker Card
        if (showFastingWidget) {
            item(key = "fasting_section", contentType = "fasting") {
                FastingTrackerView(
                    activeSession = activeFastingSession,
                    onStartFast = { protocol ->
                        val session = FastingSession(
                            id = PlatformBridge.generateUuid(),
                            protocol = protocol,
                            startTimeEpochMs = PlatformBridge.currentTimeMillis(),
                            targetDurationHours = protocol.fastHours.toDouble()
                        )
                        activeFastingSession = session
                        DudaLocalStorage.setFastingSession(session)
                    },
                    onEndFast = {
                        activeFastingSession = null
                        DudaLocalStorage.setFastingSession(null)
                    }
                )
            }
        }

        // Clean 2x2 Selector for Adding Food
        item(key = "add_food_card", contentType = "add_food") {
            val addFoodTitle = when (lang) {
                "uz" -> "Ovqat qo'shish"
                "en" -> "Log Food"
                else -> "Добавить еду"
            }
            val byPhotoTitle = when (lang) {
                "uz" -> "Rasm orqali"
                "en" -> "By Photo"
                else -> "По фото"
            }
            val byPhotoSub = when (lang) {
                "uz" -> "AI tahlil"
                "en" -> "AI dish scan"
                else -> "ИИ-анализ блюда"
            }
            val byTextTitle = when (lang) {
                "uz" -> "Matn bilan"
                "en" -> "By Text"
                else -> "Текстом"
            }
            val byTextSub = when (lang) {
                "uz" -> "Ta'rif yozish"
                "en" -> "Describe meal"
                else -> "Описать словами"
            }
            val catalogSub = when (lang) {
                "uz" -> "150+ mahsulot"
                "en" -> "150+ foods"
                else -> "Каталог 150+ блюд"
            }
            val manualSub = when (lang) {
                "uz" -> "Aniq KBJU"
                "en" -> "Exact macros"
                else -> "Точный ввод КБЖУ"
            }

            GymCard {
                GymSectionTitle(title = addFoodTitle)

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AddFoodModeTile(
                            title = byPhotoTitle,
                            subtitle = byPhotoSub,
                            selected = inputMode == FoodInputMode.PHOTO,
                            onClick = {
                                onAction(NutritionUiAction.OnCancelEditMeal)
                                inputMode = if (inputMode == FoodInputMode.PHOTO) FoodInputMode.NONE else FoodInputMode.PHOTO
                            },
                            modifier = Modifier.weight(1f)
                        )
                        AddFoodModeTile(
                            title = byTextTitle,
                            subtitle = byTextSub,
                            selected = inputMode == FoodInputMode.TEXT,
                            onClick = {
                                onAction(NutritionUiAction.OnCancelEditMeal)
                                inputMode = if (inputMode == FoodInputMode.TEXT) FoodInputMode.NONE else FoodInputMode.TEXT
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AddFoodModeTile(
                            title = strings.nutritionTabCatalog,
                            subtitle = catalogSub,
                            selected = isFoodCatalogSheetOpen,
                            onClick = { isFoodCatalogSheetOpen = true },
                            modifier = Modifier.weight(1f)
                        )
                        AddFoodModeTile(
                            title = strings.nutritionTabManual,
                            subtitle = manualSub,
                            selected = inputMode == FoodInputMode.MANUAL && state.editingMealId == null,
                            onClick = {
                                onAction(NutritionUiAction.OnCancelEditMeal)
                                draftPortionGrams = "100"
                                basePortionGrams = 100.0
                                baseCalories = 0.0
                                baseProtein = 0.0
                                baseCarbs = 0.0
                                baseFats = 0.0
                                inputMode = if (inputMode == FoodInputMode.MANUAL) FoodInputMode.NONE else FoodInputMode.MANUAL
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Draft / AI Recognition / Edit Meal Card
        val showDraftCard = inputMode != FoodInputMode.NONE ||
            state.aiAnalysisPreview != null ||
            state.editingMealId != null ||
            state.isAddMealSheetOpen

        if (showDraftCard) {
            item(key = "draft_card", contentType = "draft") {
                val preview = state.aiAnalysisPreview
                val isEditing = !state.editingMealId.isNullOrBlank()
                val showFormFields = preview != null ||
                    inputMode == FoodInputMode.MANUAL ||
                    isEditing ||
                    state.isAddMealSheetOpen

                val draftHeading = when {
                    isEditing -> strings.nutritionEditMealTitle
                    preview != null -> when (lang) {
                        "uz" -> "AI baholashni tekshiring"
                        "en" -> "Review AI Estimate"
                        else -> "Проверьте оценку ИИ"
                    }
                    showFormFields -> strings.nutritionAddMealBtn
                    inputMode == FoodInputMode.PHOTO -> when (lang) {
                        "uz" -> "Rasm orqali aniqlash"
                        "en" -> "Analyze Photo"
                        else -> "Распознать по фото"
                    }
                    else -> when (lang) {
                        "uz" -> "Ta'rif orqali aniqlash"
                        "en" -> "Analyze Description"
                        else -> "Распознать по описанию"
                    }
                }

                GymCard(borderColor = BorderHighlight) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GymKicker(
                            text = if (preview != null) strings.nutritionAiEstimateBadge else strings.nutritionMealTypeLabel
                        )
                        if (preview != null) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(AmberWarm.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = strings.nutritionAiEstimateBadge,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberWarm
                                )
                            }
                        }
                    }

                    Text(
                        text = draftHeading,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                        color = TextPrimary
                    )

                    if (preview != null && preview.aiNotes.isNotBlank()) {
                        Text(
                            text = preview.aiNotes,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    // Meal type selector
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val activeType = if (showFormFields && preview == null) state.newMealType else state.selectedMealType
                        mealTypeOptions.forEach { (typeKey, typeLabel) ->
                            GymPillTab(
                                text = typeLabel,
                                selected = activeType == typeKey,
                                onClick = {
                                    onAction(NutritionUiAction.OnSelectAnalyzerMealType(typeKey))
                                    onAction(NutritionUiAction.OnMealTypeChanged(typeKey))
                                }
                            )
                        }
                    }

                    if (!showFormFields && inputMode == FoodInputMode.PHOTO) {
                        val choosePhotoLabel = if (state.selectedPhotoBase64 != null) {
                            when (lang) {
                                "uz" -> "Rasm tanlandi ✓"
                                "en" -> "Photo Selected ✓"
                                else -> "Фото выбрано ✓"
                            }
                        } else {
                            when (lang) {
                                "uz" -> "Rasm tanlash"
                                "en" -> "Choose Photo"
                                else -> "Выбрать фото"
                            }
                        }
                        val clearPhotoLabel = when (lang) {
                            "uz" -> "Rasmni olib tashlash"
                            "en" -> "Remove Photo"
                            else -> "Убрать фото"
                        }
                        val commentLabel = when (lang) {
                            "uz" -> "Izoh (ixtiyoriy)"
                            "en" -> "Note (optional)"
                            else -> "Комментарий (необязательно)"
                        }
                        val commentPlaceholder = when (lang) {
                            "uz" -> "Masalan: 200g tovuq va guruch"
                            "en" -> "E.g. 200g grilled chicken and rice"
                            else -> "Например: 200г курицы без кожи и рис"
                        }
                        val calcBtnLabel = if (state.isAiAnalyzing) {
                            strings.loading
                        } else {
                            when (lang) {
                                "uz" -> "KBJUni hisoblash"
                                "en" -> "Estimate Macros"
                                else -> "Рассчитать КБЖУ"
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GymOutlineButton(
                                text = choosePhotoLabel,
                                onClick = pickPhoto
                            )
                            if (state.selectedPhotoBase64 != null) {
                                GymOutlineButton(
                                    text = clearPhotoLabel,
                                    onClick = { onAction(NutritionUiAction.OnClearPhoto) }
                                )
                            }
                        }
                        if (state.selectedPhotoBase64 != null) {
                            val selectedBitmap = rememberBase64ImageBitmap(state.selectedPhotoBase64)
                            if (selectedBitmap != null) {
                                Image(
                                    bitmap = selectedBitmap,
                                    contentDescription = choosePhotoLabel,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(GymWell)
                                )
                            }
                        }
                        GymLabeledField(
                            label = commentLabel,
                            value = state.aiDescriptionInput,
                            onValueChange = { onAction(NutritionUiAction.OnAiDescriptionChanged(it)) },
                            placeholder = commentPlaceholder
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GymPrimaryButton(
                                text = calcBtnLabel,
                                enabled = !state.isAiAnalyzing && (state.selectedPhotoBase64 != null || state.aiDescriptionInput.isNotBlank()),
                                onClick = { onAction(NutritionUiAction.OnRunAiAnalysis) },
                                modifier = Modifier.weight(1.3f)
                            )
                            GymOutlineButton(
                                text = strings.cancel,
                                onClick = { inputMode = FoodInputMode.NONE },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else if (!showFormFields && inputMode == FoodInputMode.TEXT) {
                        val descLabel = when (lang) {
                            "uz" -> "Taomni ta'riflang"
                            "en" -> "Describe your meal"
                            else -> "Опишите блюдо"
                        }
                        val calcBtnLabel = if (state.isAiAnalyzing) {
                            strings.loading
                        } else {
                            when (lang) {
                                "uz" -> "KBJUni hisoblash"
                                "en" -> "Estimate Macros"
                                else -> "Рассчитать КБЖУ"
                            }
                        }
                        GymLabeledField(
                            label = descLabel,
                            value = state.aiDescriptionInput,
                            onValueChange = { onAction(NutritionUiAction.OnAiDescriptionChanged(it)) },
                            placeholder = quickPrompts.firstOrNull() ?: "",
                            singleLine = false
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickPrompts.forEach { prompt ->
                                GymPillTab(
                                    text = prompt,
                                    selected = state.aiDescriptionInput == prompt,
                                    onClick = { onAction(NutritionUiAction.OnAiDescriptionChanged(prompt)) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GymPrimaryButton(
                                text = calcBtnLabel,
                                enabled = !state.isAiAnalyzing && state.aiDescriptionInput.isNotBlank(),
                                onClick = { onAction(NutritionUiAction.OnRunAiAnalysis) },
                                modifier = Modifier.weight(1.3f)
                            )
                            GymOutlineButton(
                                text = strings.cancel,
                                onClick = { inputMode = FoodInputMode.NONE },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else if (showFormFields) {
                        GymLabeledField(
                            label = strings.nutritionMealNameLabel,
                            value = state.newMealName,
                            onValueChange = { onAction(NutritionUiAction.OnMealNameChanged(it)) },
                            placeholder = quickPrompts.firstOrNull() ?: ""
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GymLabeledField(
                                label = strings.nutritionPortionGramsLabel,
                                value = draftPortionGrams,
                                onValueChange = { raw ->
                                    val cleaned = raw.filter { c -> c.isDigit() }
                                    draftPortionGrams = cleaned
                                    val newGrams = cleaned.toDoubleOrNull()
                                    if (newGrams != null && newGrams > 0.0 && basePortionGrams > 0.0 && baseCalories > 0.0) {
                                        val ratio = newGrams / basePortionGrams
                                        onAction(NutritionUiAction.OnMealCaloriesChanged((baseCalories * ratio).roundToInt().toString()))
                                        onAction(NutritionUiAction.OnMealProteinChanged(formatMacroDisplay(baseProtein * ratio)))
                                        onAction(NutritionUiAction.OnMealCarbsChanged(formatMacroDisplay(baseCarbs * ratio)))
                                        onAction(NutritionUiAction.OnMealFatsChanged(formatMacroDisplay(baseFats * ratio)))
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            GymLabeledField(
                                label = "${strings.nutritionCaloriesLabel}, ${strings.unitKcal}",
                                value = state.newMealCalories,
                                onValueChange = { raw ->
                                    val cleaned = raw.filter { c -> c.isDigit() }
                                    onAction(NutritionUiAction.OnMealCaloriesChanged(cleaned))
                                    val parsed = cleaned.toDoubleOrNull()
                                    if (parsed != null) {
                                        baseCalories = parsed
                                        basePortionGrams = draftPortionGrams.toDoubleOrNull()?.takeIf { it > 0.0 } ?: 100.0
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GymLabeledField(
                                label = "${strings.nutritionProtein}, ${strings.unitGramShort}",
                                value = state.newMealProtein,
                                onValueChange = { raw ->
                                    val cleaned = raw.filter { c -> c.isDigit() || c == '.' || c == ',' }
                                    onAction(NutritionUiAction.OnMealProteinChanged(cleaned))
                                    cleaned.replace(',', '.').toDoubleOrNull()?.let { baseProtein = it }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            GymLabeledField(
                                label = "${strings.nutritionCarbs}, ${strings.unitGramShort}",
                                value = state.newMealCarbs,
                                onValueChange = { raw ->
                                    val cleaned = raw.filter { c -> c.isDigit() || c == '.' || c == ',' }
                                    onAction(NutritionUiAction.OnMealCarbsChanged(cleaned))
                                    cleaned.replace(',', '.').toDoubleOrNull()?.let { baseCarbs = it }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            GymLabeledField(
                                label = "${strings.nutritionFats}, ${strings.unitGramShort}",
                                value = state.newMealFats,
                                onValueChange = { raw ->
                                    val cleaned = raw.filter { c -> c.isDigit() || c == '.' || c == ',' }
                                    onAction(NutritionUiAction.OnMealFatsChanged(cleaned))
                                    cleaned.replace(',', '.').toDoubleOrNull()?.let { baseFats = it }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GymPrimaryButton(
                                text = if (state.isSavingMeal) strings.loading else strings.save,
                                enabled = !state.isSavingMeal && state.newMealName.isNotBlank() && state.newMealCalories.isNotBlank(),
                                onClick = {
                                    if (preview != null) {
                                        onAction(NutritionUiAction.OnConfirmAiPreview)
                                    } else {
                                        onAction(NutritionUiAction.OnSaveMeal)
                                    }
                                    inputMode = FoodInputMode.NONE
                                },
                                modifier = Modifier.weight(1.3f)
                            )
                            GymOutlineButton(
                                text = strings.cancel,
                                onClick = {
                                    if (preview != null) onAction(NutritionUiAction.OnDismissAiPreview)
                                    if (isEditing) onAction(NutritionUiAction.OnCancelEditMeal)
                                    if (state.isAddMealSheetOpen) onAction(NutritionUiAction.OnCloseAddMealSheet)
                                    inputMode = FoodInputMode.NONE
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Meals Log Card
        item(key = "meals_card", contentType = "meals") {
            val emptyMealsTitle = when (lang) {
                "uz" -> "Bu kunda hozircha yozuvlar yo'q"
                "en" -> "No meals logged for this day"
                else -> "Записей за этот день пока нет"
            }
            val emptyMealsSub = when (lang) {
                "uz" -> "Rasm, matn, katalog yoki qo'lda ovqat qo'shing."
                "en" -> "Add a meal via photo, text, food catalog, or manual entry."
                else -> "Добавьте блюдо по фото, текстом, из базы или вручную."
            }

            GymCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.nutritionMealsTitle,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "${state.meals.size} · ${formatSpacedInt(state.totalCalories)} ${strings.unitKcal}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                if (state.meals.isEmpty()) {
                    GymInnerWell {
                        Text(
                            text = emptyMealsTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = emptyMealsSub,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.meals.forEach { meal ->
                            MealLogRowItem(
                                meal = meal,
                                tz = tz,
                                lang = lang,
                                mealTypeOptions = mealTypeOptions,
                                onEdit = {
                                    val estGrams = parseItemsGrams(meal.items.map { it.portion }) ?: 100.0
                                    draftPortionGrams = estGrams.roundToInt().toString()
                                    basePortionGrams = estGrams
                                    baseCalories = meal.calories.toDouble()
                                    baseProtein = meal.proteinG
                                    baseCarbs = meal.carbsG
                                    baseFats = meal.fatsG
                                    onAction(NutritionUiAction.OnStartEditMeal(meal))
                                    inputMode = FoodInputMode.MANUAL
                                },
                                onRepeat = {
                                    onAction(NutritionUiAction.OnRepeatMeal(meal))
                                },
                                onDelete = { onAction(NutritionUiAction.OnDeleteMeal(meal.id)) }
                            )
                        }
                    }
                }
            }
        }

        // Hydration Card
        item(key = "water_card", contentType = "water") {
            val portions = state.waterMl / 250
            val litersUnit = when (lang) {
                "uz" -> "l"
                "en" -> "L"
                else -> "л"
            }
            val resetLabel = when (lang) {
                "uz" -> "Tozalash"
                "en" -> "Reset"
                else -> "Сброс"
            }
            GymCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.nutritionWater,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.4).sp,
                        color = TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(DarkSurfaceHigh)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "$portions × 250 ${strings.unitMl}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            style = TextStyle(fontFeatureSettings = "tnum")
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateToProfile),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatLiters(state.waterMl, lang),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-1).sp,
                        color = TextPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Text(
                        text = "/ ${formatLiters(state.targetWaterMl, lang)} $litersUnit",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }

                GymProgressBar(
                    progress = waterProgress,
                    heightDp = 8,
                    color = InfoAccent
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GymPrimaryButton(
                        text = "+ 250 ${strings.unitMl}",
                        onClick = { onAction(NutritionUiAction.OnAddWater(250)) },
                        modifier = Modifier.weight(1.3f)
                    )
                    GymOutlineButton(
                        text = "− 250",
                        enabled = state.waterMl >= 250,
                        onClick = { onAction(NutritionUiAction.OnAddWater(-250)) },
                        modifier = Modifier.weight(1f)
                    )
                    GymOutlineButton(
                        text = resetLabel,
                        enabled = state.waterMl > 0,
                        onClick = { showWaterResetConfirm = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    if (showWaterResetConfirm) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val confirmPrompt = when (lang) {
            "uz" -> "${state.selectedDate} sanasi uchun suv hisoblagichini tozalaysizmi?"
            "en" -> "Reset water intake for ${state.selectedDate}?"
            else -> "Сбросить счётчик воды за ${state.selectedDate}?"
        }
        val confirmBtn = when (lang) {
            "uz" -> "Tozalash"
            "en" -> "Reset"
            else -> "Сбросить"
        }
        ModalBottomSheet(
            onDismissRequest = { showWaterResetConfirm = false },
            sheetState = sheetState,
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 4.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(DarkSurfaceElevated)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GymKicker(text = strings.waterHydration)
                Text(
                    text = confirmPrompt,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.4).sp,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GymOutlineButton(
                        text = strings.cancel,
                        onClick = { showWaterResetConfirm = false },
                        modifier = Modifier.weight(1f)
                    )
                    GymPrimaryButton(
                        text = confirmBtn,
                        onClick = {
                            if (state.waterMl > 0) {
                                onAction(NutritionUiAction.OnAddWater(-state.waterMl))
                            }
                            showWaterResetConfirm = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun MacroSummaryTile(
    label: String,
    current: Double,
    target: Int,
    unitGram: String,
    progress: Float,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurfaceHigh)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatMacroDisplay(current),
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.4).sp,
                color = TextPrimary,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Text(
                text = " / $target $unitGram",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                style = TextStyle(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(bottom = 2.dp),
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(DarkSurface)
        ) {
            if (clamped > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(clamped)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun AddFoodModeTile(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) AccentLime else DarkSurfaceHigh)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) GymInkOnLight else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (selected) GymInkOnLight.copy(alpha = 0.75f) else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MealLogRowItem(
    meal: MealLog,
    tz: TimeZone,
    lang: String,
    mealTypeOptions: List<Pair<String, String>>,
    onEdit: () -> Unit,
    onRepeat: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalDudaStrings.current
    val mealTypeLocalized = mealTypeOptions.find { it.first.equals(meal.mealType, ignoreCase = true) }?.second ?: meal.mealType
    val timeStr = remember(meal.loggedAt) {
        runCatching {
            val ldt = Instant.parse(meal.loggedAt).toLocalDateTime(tz)
            "${ldt.hour.toString().padStart(2, '0')}:${ldt.minute.toString().padStart(2, '0')}"
        }.getOrNull() ?: ""
    }
    val metaLine = if (timeStr.isNotBlank()) "$mealTypeLocalized · $timeStr" else mealTypeLocalized
    val protShort = when (lang) {
        "uz" -> "O"
        "en" -> "P"
        else -> "Б"
    }
    val carbShort = when (lang) {
        "uz" -> "U"
        "en" -> "C"
        else -> "У"
    }
    val fatShort = when (lang) {
        "uz" -> "Y"
        "en" -> "F"
        else -> "Ж"
    }
    val repeatLabel = strings.historyRepeatWorkoutBtn

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurfaceHigh)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = metaLine,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Text(
                    text = meal.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = "${meal.calories}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-0.5).sp,
                    color = AccentLime,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = strings.unitKcal,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MealMacroChip(text = "$protShort ${formatMacroDisplay(meal.proteinG)} ${strings.unitGramShort}")
            MealMacroChip(text = "$carbShort ${formatMacroDisplay(meal.carbsG)} ${strings.unitGramShort}")
            MealMacroChip(text = "$fatShort ${formatMacroDisplay(meal.fatsG)} ${strings.unitGramShort}")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MealActionChip(text = strings.commonEdit, onClick = onEdit)
            MealActionChip(text = repeatLabel, onClick = onRepeat)
            MealActionChip(text = strings.delete, onClick = onDelete, isDestructive = true)
        }
    }
}

@Composable
private fun MealMacroChip(text: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(DarkSurface)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
private fun MealActionChip(
    text: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isDestructive) CrimsonRed.copy(alpha = 0.14f) else DarkSurface)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDestructive) CrimsonRed else TextSecondary
        )
    }
}

private val gramsNumberRegex = Regex("""(\d+(?:[.,]\d+)?)""")

private fun parseItemsGrams(portions: List<String>): Double? {
    val total = portions.sumOf { raw ->
        gramsNumberRegex.find(raw)?.groupValues?.getOrNull(1)?.replace(',', '.')?.toDoubleOrNull() ?: 0.0
    }
    return total.takeIf { it > 0.0 }
}

private fun formatMacroDisplay(value: Double): String {
    if (!value.isFinite()) return "0"
    val rounded = round(value * 10.0) / 10.0
    val asLong = rounded.toLong()
    return if (abs(rounded - asLong.toDouble()) < 0.001) asLong.toString() else rounded.toString()
}

private fun formatFullDateWithWeekday(isoDate: String, lang: String): String {
    return runCatching {
        val d = LocalDate.parse(isoDate)
        when (lang.lowercase()) {
            "uz" -> {
                val weekday = when (d.dayOfWeek) {
                    DayOfWeek.MONDAY -> "Dushanba"
                    DayOfWeek.TUESDAY -> "Seshanba"
                    DayOfWeek.WEDNESDAY -> "Chorshanba"
                    DayOfWeek.THURSDAY -> "Payshanba"
                    DayOfWeek.FRIDAY -> "Juma"
                    DayOfWeek.SATURDAY -> "Shanba"
                    DayOfWeek.SUNDAY -> "Yakshanba"
                    else -> ""
                }
                val months = listOf(
                    "yanvar", "fevral", "mart", "aprel", "may", "iyun",
                    "iyul", "avgust", "sentyabr", "oktyabr", "noyabr", "dekabr"
                )
                val month = months.getOrElse(d.monthNumber - 1) { "" }
                "$weekday, ${d.dayOfMonth}-$month ${d.year}"
            }
            "en" -> {
                val weekday = when (d.dayOfWeek) {
                    DayOfWeek.MONDAY -> "Monday"
                    DayOfWeek.TUESDAY -> "Tuesday"
                    DayOfWeek.WEDNESDAY -> "Wednesday"
                    DayOfWeek.THURSDAY -> "Thursday"
                    DayOfWeek.FRIDAY -> "Friday"
                    DayOfWeek.SATURDAY -> "Saturday"
                    DayOfWeek.SUNDAY -> "Sunday"
                    else -> ""
                }
                val months = listOf(
                    "January", "February", "March", "April", "May", "June",
                    "July", "August", "September", "October", "November", "December"
                )
                val month = months.getOrElse(d.monthNumber - 1) { "" }
                "$weekday, $month ${d.dayOfMonth}, ${d.year}"
            }
            else -> {
                val weekday = when (d.dayOfWeek) {
                    DayOfWeek.MONDAY -> "Понедельник"
                    DayOfWeek.TUESDAY -> "Вторник"
                    DayOfWeek.WEDNESDAY -> "Среда"
                    DayOfWeek.THURSDAY -> "Четверг"
                    DayOfWeek.FRIDAY -> "Пятница"
                    DayOfWeek.SATURDAY -> "Суббота"
                    DayOfWeek.SUNDAY -> "Воскресенье"
                    else -> ""
                }
                val months = listOf(
                    "января", "февраля", "марта", "апреля", "мая", "июня",
                    "июля", "августа", "сентября", "октября", "ноября", "декабря"
                )
                val month = months.getOrElse(d.monthNumber - 1) { "" }
                "$weekday, ${d.dayOfMonth} $month ${d.year}"
            }
        }
    }.getOrElse { isoDate }
}

private fun formatLiters(ml: Int, lang: String): String {
    val l = round((ml / 1000.0) * 10.0) / 10.0
    return if (lang.lowercase() == "en") l.toString() else l.toString().replace('.', ',')
}

private fun formatSpacedInt(value: Int): String {
    val raw = value.toString()
    if (raw.length <= 3) return raw
    val sb = StringBuilder()
    var count = 0
    for (i in raw.length - 1 downTo 0) {
        sb.append(raw[i])
        count++
        if (count % 3 == 0 && i > 0) sb.append(' ')
    }
    return sb.reverse().toString()
}
