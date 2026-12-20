package dev.neverpaid.health.features.nutrition

import androidx.lifecycle.viewModelScope
import dev.neverpaid.health.core.mvi.BaseViewModel
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.domain.model.MealLog
import dev.neverpaid.health.domain.repository.NeverPaidRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.math.abs
import kotlin.math.round
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class NutritionViewModel(
    private val repository: NeverPaidRepository
) : BaseViewModel<NutritionUiAction, NutritionUiState, NutritionUiEffect>(
    initialState = NutritionUiState(isLoading = true)
) {

    private var mealsJob: kotlinx.coroutines.Job? = null
    private var waterJob: kotlinx.coroutines.Job? = null
    private var refreshJob: kotlinx.coroutines.Job? = null

    init {
        val today = PlatformBridge.formatDate(PlatformBridge.currentTimeMillis(), "yyyy-MM-dd")
        updateState { copy(selectedDate = today) }
        repository.getUserPreferences()
            .onEach { prefs ->
                updateState {
                    copy(
                        targetCalories = prefs.calorieTarget,
                        targetProtein = prefs.proteinTargetG,
                        targetCarbs = prefs.carbsTargetG,
                        targetFats = prefs.fatsTargetG,
                        targetWaterMl = prefs.waterGoalMl
                    )
                }
            }
            .launchIn(viewModelScope)
        loadNutritionData(today)
    }

    override fun onAction(action: NutritionUiAction) {
        when (action) {
            is NutritionUiAction.OnSelectDate -> {
                updateState { copy(selectedDate = action.date) }
                loadNutritionData(action.date)
            }
            is NutritionUiAction.OnShiftDateDays -> {
                val todayMs = PlatformBridge.currentTimeMillis()
                val currentStr = currentState.selectedDate
                val targetDateStr = shiftDateString(currentStr, action.deltaDays, todayMs)
                updateState { copy(selectedDate = targetDateStr) }
                loadNutritionData(targetDateStr)
            }
            is NutritionUiAction.OnAddWater -> addWater(action.amountMl)
            is NutritionUiAction.OnSelectAnalyzerMealType -> {
                updateState { copy(selectedMealType = action.type) }
            }
            is NutritionUiAction.OnAiDescriptionChanged -> {
                updateState { copy(aiDescriptionInput = action.desc) }
            }
            is NutritionUiAction.OnPhotoPicked -> {
                updateState { copy(selectedPhotoBase64 = action.base64Jpeg) }
            }
            NutritionUiAction.OnClearPhoto -> {
                updateState { copy(selectedPhotoBase64 = null) }
            }
            NutritionUiAction.OnRunAiAnalysis -> runAiFoodAnalysis()
            NutritionUiAction.OnConfirmAiPreview -> confirmAiPreviewMeal()
            NutritionUiAction.OnDismissAiPreview -> {
                updateState { copy(aiAnalysisPreview = null) }
            }
            NutritionUiAction.OnOpenAddMealSheet -> {
                updateState {
                    copy(
                        isAddMealSheetOpen = true,
                        editingMealId = null,
                        aiAnalysisPreview = null,
                        newMealType = currentState.selectedMealType,
                        newMealName = "",
                        newMealCalories = "",
                        newMealProtein = "",
                        newMealFats = "",
                        newMealCarbs = ""
                    )
                }
            }
            NutritionUiAction.OnCloseAddMealSheet -> {
                updateState { copy(isAddMealSheetOpen = false, editingMealId = null) }
            }
            is NutritionUiAction.OnStartEditMeal -> {
                val meal = action.meal
                updateState {
                    copy(
                        editingMealId = meal.id,
                        aiAnalysisPreview = null,
                        selectedMealType = meal.mealType,
                        newMealType = meal.mealType,
                        newMealName = meal.name,
                        newMealCalories = meal.calories.toString(),
                        newMealProtein = formatMacroInput(meal.proteinG),
                        newMealFats = formatMacroInput(meal.fatsG),
                        newMealCarbs = formatMacroInput(meal.carbsG)
                    )
                }
            }
            NutritionUiAction.OnCancelEditMeal -> {
                updateState {
                    copy(
                        editingMealId = null,
                        aiAnalysisPreview = null,
                        newMealName = "",
                        newMealCalories = "",
                        newMealProtein = "",
                        newMealFats = "",
                        newMealCarbs = ""
                    )
                }
            }
            is NutritionUiAction.OnRepeatMeal -> {
                if (currentState.isSavingMeal) return
                val src = action.meal
                val repeated = MealLog(
                    id = PlatformBridge.generateUuid(),
                    date = currentState.selectedDate,
                    mealType = src.mealType,
                    name = src.name,
                    calories = src.calories,
                    proteinG = roundToTenth(src.proteinG),
                    fatG = roundToTenth(src.fatsG),
                    carbsG = roundToTenth(src.carbsG),
                    items = src.items
                )
                persistMeal(repeated, fromAi = false, isUpdate = false)
            }
            is NutritionUiAction.OnLogCatalogFood -> {
                if (currentState.isSavingMeal) return
                val catalogMeal = MealLog(
                    id = PlatformBridge.generateUuid(),
                    date = currentState.selectedDate,
                    mealType = currentState.selectedMealType.ifBlank { "lunch" },
                    name = action.name.trim(),
                    calories = action.calories.roundToInt().coerceAtLeast(0),
                    proteinG = roundToTenth(action.protein.coerceAtLeast(0.0)),
                    fatG = roundToTenth(action.fats.coerceAtLeast(0.0)),
                    carbsG = roundToTenth(action.carbs.coerceAtLeast(0.0))
                )
                persistMeal(catalogMeal, fromAi = false, isUpdate = false)
            }
            is NutritionUiAction.OnMealTypeChanged -> updateState { copy(newMealType = action.type) }
            is NutritionUiAction.OnMealNameChanged -> updateState { copy(newMealName = action.name) }
            is NutritionUiAction.OnMealCaloriesChanged -> updateState { copy(newMealCalories = action.calories) }
            is NutritionUiAction.OnMealProteinChanged -> updateState { copy(newMealProtein = action.protein) }
            is NutritionUiAction.OnMealFatsChanged -> updateState { copy(newMealFats = action.fats) }
            is NutritionUiAction.OnMealCarbsChanged -> updateState { copy(newMealCarbs = action.carbs) }
            NutritionUiAction.OnSaveMeal -> saveMeal()
            is NutritionUiAction.OnDeleteMeal -> deleteMeal(action.mealId)
        }
    }

    private fun loadNutritionData(date: String) {
        mealsJob?.cancel()
        waterJob?.cancel()
        refreshJob?.cancel()
        updateState {
            copy(
                isLoading = true,
                editingMealId = null,
                meals = emptyList(),
                totalCalories = 0,
                totalProtein = 0.0,
                totalFats = 0.0,
                totalCarbs = 0.0,
                waterMl = 0
            )
        }
        refreshJob = launchGuarded(
            onError = { updateState { copy(isLoading = false) } }
        ) {
            repository.refreshDailyNutrition(date)
        }

        mealsJob = launchGuarded(
            onError = { err ->
                updateState { copy(isLoading = false) }
                sendError(err)
            }
        ) {
            repository.getMealLogs(date).collectLatest { logs ->
                val cals = logs.sumOf { it.calories }
                val prot = roundToTenth(logs.sumOf { it.proteinG })
                val fats = roundToTenth(logs.sumOf { it.fatsG })
                val carbs = roundToTenth(logs.sumOf { it.carbsG })

                updateState {
                    copy(
                        meals = logs,
                        totalCalories = cals,
                        totalProtein = prot,
                        totalFats = fats,
                        totalCarbs = carbs,
                        isLoading = false
                    )
                }
            }
        }

        waterJob = launchGuarded(onError = { err -> sendError(err) }) {
            repository.getWaterMl(date).collectLatest { ml ->
                updateState { copy(waterMl = ml) }
            }
        }
    }

    private fun addWater(amountMl: Int) {
        val date = currentState.selectedDate
        launchGuarded(onError = { err -> sendError(err) }) {
            repository.addWater(date, amountMl)
        }
    }

    private fun runAiFoodAnalysis() {
        val desc = currentState.aiDescriptionInput.trim()
        val photo = currentState.selectedPhotoBase64
        if (desc.isEmpty() && photo.isNullOrBlank()) {
            sendEffect(NutritionUiEffect.ShowToast("Добавьте фото блюда или опишите его текстом"))
            return
        }

        updateState { copy(isAiAnalyzing = true, aiAnalysisPreview = null, editingMealId = null) }

        launchGuarded(
            onError = { err ->
                updateState { copy(isAiAnalyzing = false) }
                sendEffect(NutritionUiEffect.ShowToast(err.message ?: "Ошибка ИИ-анализа"))
            }
        ) {
            val result = if (!photo.isNullOrBlank()) {
                repository.analyzeFoodPhotoFull(
                    imageBase64 = photo,
                    notes = desc
                )
            } else {
                repository.estimateFoodTextFull(desc)
            }
            updateState {
                copy(
                    isAiAnalyzing = false,
                    aiAnalysisPreview = result,
                    editingMealId = null,
                    newMealName = result.mealName,
                    newMealCalories = result.totalCalories.toString(),
                    newMealProtein = formatMacroInput(result.proteinG),
                    newMealFats = formatMacroInput(result.fatG),
                    newMealCarbs = formatMacroInput(result.carbsG)
                )
            }
        }
    }

    private fun roundToTenth(value: Double): Double {
        if (!value.isFinite()) return 0.0
        return round(value * 10.0) / 10.0
    }

    private fun formatMacroInput(value: Double): String {
        val rounded = roundToTenth(value)
        val asLong = rounded.toLong()
        return if (abs(rounded - asLong.toDouble()) < 0.001) asLong.toString() else rounded.toString()
    }

    private fun readNutritionNumber(input: String, fallback: Double = 0.0): Double {
        val value = if (input.isBlank()) fallback else input.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
        return if (value.isFinite()) value.coerceAtLeast(0.0) else 0.0
    }

    private fun confirmAiPreviewMeal() {
        if (currentState.isSavingMeal) return
        val preview = currentState.aiAnalysisPreview ?: return
        val newMeal = MealLog(
            id = PlatformBridge.generateUuid(),
            date = currentState.selectedDate,
            mealType = currentState.selectedMealType,
            name = currentState.newMealName.trim().ifBlank { preview.mealName },
            calories = readNutritionNumber(currentState.newMealCalories, preview.calories.toDouble()).roundToInt(),
            proteinG = roundToTenth(readNutritionNumber(currentState.newMealProtein, preview.proteinG)),
            fatG = roundToTenth(readNutritionNumber(currentState.newMealFats, preview.fatG)),
            carbsG = roundToTenth(readNutritionNumber(currentState.newMealCarbs, preview.carbsG)),
            items = preview.foodItems
        )

        persistMeal(newMeal, fromAi = true, isUpdate = false)
    }

    private fun saveMeal() {
        if (currentState.isSavingMeal) return
        val name = currentState.newMealName.trim()
        val cals = readNutritionNumber(currentState.newMealCalories).roundToInt()
        val prot = roundToTenth(readNutritionNumber(currentState.newMealProtein))
        val fats = roundToTenth(readNutritionNumber(currentState.newMealFats))
        val carbs = roundToTenth(readNutritionNumber(currentState.newMealCarbs))

        if (name.isEmpty() || cals < 0 || listOf(prot, fats, carbs).any { !it.isFinite() || it < 0 }) return

        val editingId = currentState.editingMealId
        if (!editingId.isNullOrBlank()) {
            val existing = currentState.meals.find { it.id == editingId }
            val updatedMeal = MealLog(
                id = editingId,
                date = existing?.date?.ifBlank { currentState.selectedDate } ?: currentState.selectedDate,
                mealType = currentState.newMealType,
                name = name,
                calories = cals,
                proteinG = prot,
                fatG = fats,
                carbsG = carbs,
                items = existing?.items ?: emptyList(),
                loggedAt = existing?.loggedAt ?: ""
            )
            persistMeal(updatedMeal, fromAi = false, isUpdate = true)
            return
        }

        val newMeal = MealLog(
            id = PlatformBridge.generateUuid(),
            date = currentState.selectedDate,
            mealType = currentState.newMealType,
            name = name,
            calories = cals,
            proteinG = prot,
            fatG = fats,
            carbsG = carbs
        )

        persistMeal(newMeal, fromAi = false, isUpdate = false)
    }

    private fun persistMeal(meal: MealLog, fromAi: Boolean, isUpdate: Boolean) {
        updateState { copy(isSavingMeal = true) }
        launchGuarded(onError = { error ->
            updateState { copy(isSavingMeal = false) }
            sendError(error)
        }) {
            if (isUpdate) {
                repository.updateMealLog(meal)
            } else {
                repository.addMealLog(meal)
            }
            updateState {
                copy(
                    isSavingMeal = false,
                    isAddMealSheetOpen = false,
                    editingMealId = null,
                    aiAnalysisPreview = if (fromAi) null else aiAnalysisPreview,
                    aiDescriptionInput = if (fromAi) "" else aiDescriptionInput,
                    selectedPhotoBase64 = if (fromAi) null else selectedPhotoBase64,
                    newMealName = "", newMealCalories = "", newMealProtein = "",
                    newMealFats = "", newMealCarbs = ""
                )
            }
        }
    }

    private fun deleteMeal(mealId: String) {
        launchGuarded(onError = { err -> sendError(err) }) {
            repository.deleteMealLog(mealId, currentState.selectedDate)
        }
    }

    private fun shiftDateString(currentDate: String, deltaDays: Int, fallbackMs: Long): String {
        return runCatching {
            val parts = currentDate.split("-").map { it.toInt() }
            val date = LocalDate(parts[0], parts[1], parts[2])
            val shifted = date.plus(deltaDays, DateTimeUnit.DAY)
            shifted.toString()
        }.getOrElse {
            PlatformBridge.formatDate(fallbackMs + deltaDays * 86400000L, "yyyy-MM-dd")
        }
    }
}
