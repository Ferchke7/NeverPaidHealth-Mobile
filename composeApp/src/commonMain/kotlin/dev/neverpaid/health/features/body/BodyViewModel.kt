package dev.neverpaid.health.features.body

import androidx.lifecycle.viewModelScope
import dev.neverpaid.health.core.math.StrengthCalculator
import dev.neverpaid.health.core.mvi.BaseViewModel
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.domain.model.SaveBodyLogRequestDto
import dev.neverpaid.health.domain.repository.NeverPaidRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlin.math.roundToInt

class BodyViewModel(
    private val repository: NeverPaidRepository
) : BaseViewModel<BodyUiAction, BodyUiState, BodyUiEffect>(
    initialState = BodyUiState(isLoading = true)
) {

    private var hasManualCalc: Boolean = false

    init {
        observeBodyStreams()
        refreshRemoteBodyLogs()
    }

    override fun onAction(action: BodyUiAction) {
        when (action) {
            BodyUiAction.OnOpenAddDialog -> updateState { copy(isAddDialogOpen = true) }
            BodyUiAction.OnDismissAddDialog -> updateState { copy(isAddDialogOpen = false) }
            is BodyUiAction.OnSaveFullMeasurement -> {
                if (action.weightKg <= 0.0) return
                updateState { copy(isAddDialogOpen = false) }
                launchGuarded(
                    onError = { err ->
                        sendError(err)
                        sendEffect(BodyUiEffect.ShowToast(err.message ?: "Ошибка сохранения замера"))
                    }
                ) {
                    val today = PlatformBridge.formatDate(PlatformBridge.currentTimeMillis(), "yyyy-MM-dd")
                    repository.saveBodyMeasurementFull(
                        SaveBodyLogRequestDto(
                            logDate = today,
                            weightKg = action.weightKg,
                            heightCm = action.heightCm.coerceAtLeast(0.0),
                            bodyFatPercentage = action.bodyFatPct,
                            neckCm = action.neckCm,
                            waistCm = action.waistCm,
                            hipCm = action.hipCm,
                            shouldersCm = action.shouldersCm,
                            wristCm = action.wristCm,
                            ankleCm = action.ankleCm,
                            chestCm = action.chestCm,
                            armsCm = action.bicepsCm,
                            thighsCm = action.thighsCm,
                            calvesCm = action.calvesCm,
                            notes = action.notes
                        )
                    )
                    sendEffect(BodyUiEffect.ShowToast("Замер сохранён"))
                }
            }
            is BodyUiAction.OnDeleteMeasurement -> {
                launchGuarded(
                    onError = { err ->
                        sendError(err)
                        sendEffect(BodyUiEffect.ShowToast(err.message ?: "Ошибка удаления"))
                    }
                ) {
                    repository.deleteBodyMeasurement(action.loggedDate)
                    sendEffect(BodyUiEffect.ShowToast("Запись удалена"))
                }
            }
            BodyUiAction.OnToggleBmiCalculator -> {
                updateState { copy(showBmiCalculator = !showBmiCalculator) }
            }
            is BodyUiAction.OnUpdateBmiParams -> {
                hasManualCalc = true
                recalculateBmrTdee(
                    gender = action.gender,
                    age = action.age,
                    heightCm = action.heightCm,
                    weightKg = action.weightKg,
                    activity = action.activityMultiplier
                )
            }
            BodyUiAction.OnOpenTargetWeightModal -> {
                updateState { copy(isTargetWeightModalOpen = true) }
            }
            BodyUiAction.OnCloseTargetWeightModal -> {
                updateState { copy(isTargetWeightModalOpen = false) }
            }
            is BodyUiAction.OnSaveTargetWeight -> {
                val validTarget = action.targetKg?.takeIf { it > 0.0 }
                updateState { copy(isTargetWeightModalOpen = false, targetWeightKg = validTarget) }
                launchGuarded(
                    onError = { err ->
                        sendError(err)
                        sendEffect(BodyUiEffect.ShowToast(err.message ?: "Ошибка обновления цели"))
                    }
                ) {
                    val prefs = repository.getUserPreferences().first()
                    repository.updateProfilePreferences(prefs.copy(targetWeightKg = validTarget ?: 0.0))
                    sendEffect(BodyUiEffect.ShowToast("Целевой вес обновлён"))
                }
            }
            is BodyUiAction.OnSaveBodyAndCalorieGoals -> {
                val validTarget = action.targetKg?.takeIf { it > 0.0 }
                val nextCal = action.calorieTarget?.takeIf { it in 800..10000 }
                updateState {
                    copy(
                        isTargetWeightModalOpen = false,
                        targetWeightKg = validTarget,
                        calorieTarget = nextCal ?: calorieTarget
                    )
                }
                launchGuarded(
                    onError = { err ->
                        sendError(err)
                        sendEffect(BodyUiEffect.ShowToast(err.message ?: "Ошибка сохранения целей"))
                    }
                ) {
                    val prefs = repository.getUserPreferences().first()
                    val updatedCal = nextCal ?: prefs.calorieTarget
                    repository.updateProfilePreferences(
                        prefs.copy(
                            targetWeightKg = validTarget ?: 0.0,
                            calorieTarget = updatedCal
                        )
                    )
                    if (nextCal != null) {
                        repository.updateUserStatsLocal { it.copy(targetCalories = nextCal) }
                    }
                    sendEffect(BodyUiEffect.ShowToast("Цели сохранены"))
                }
            }
        }
    }

    private fun observeBodyStreams() {
        combine(
            repository.getBodyMeasurements(),
            repository.getUserPreferences()
        ) { list, prefs ->
            val sorted = list.sortedBy { it.loggedDate }
            val latest = sorted.lastOrNull()
            val firstWeight = sorted.firstOrNull()?.weightKg ?: 0.0
            val latestWeight = latest?.weightKg ?: if (hasManualCalc) currentState.latestWeightKg else 0.0
            val height = latest?.heightCm?.takeIf { it > 0.0 } ?: if (hasManualCalc) currentState.heightCm else 0.0
            val weights = sorted.map { it.weightKg }.filter { it > 0.0 }
            val movingAvg = if (weights.isNotEmpty()) StrengthCalculator.calculate7DayMovingAverage(weights) else null

            val effectiveAge = currentState.age.takeIf { it > 0 } ?: 26
            val hasBothWeightAndHeight = latestWeight > 0.0 && height > 0.0
            val bmi = if (hasBothWeightAndHeight) (StrengthCalculator.calculateBMI(latestWeight, height) ?: 0.0) else 0.0
            val bmr = if (hasBothWeightAndHeight) computeMifflinBmr(currentState.gender, latestWeight, height, effectiveAge) else 0
            val tdee = if (bmr > 0) (bmr * currentState.activityMultiplier).roundToInt() else 0

            updateState {
                copy(
                    measurements = sorted.reversed(),
                    startWeightKg = firstWeight,
                    latestWeightKg = latestWeight,
                    targetWeightKg = prefs.targetWeightKg.takeIf { it > 0.0 },
                    calorieTarget = prefs.calorieTarget,
                    movingAverage7DayKg = movingAvg,
                    heightCm = height,
                    bmi = bmi,
                    bmrCalories = bmr,
                    tdeeCalories = tdee,
                    isLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }

    private fun refreshRemoteBodyLogs() {
        launchGuarded(
            onError = { updateState { copy(isLoading = false) } }
        ) {
            repository.refreshBodyMeasurements()
            repository.getBodyTrend(30)
            updateState { copy(isLoading = false) }
        }
    }

    private fun recalculateBmrTdee(
        gender: String,
        age: Int,
        heightCm: Double,
        weightKg: Double,
        activity: Double
    ) {
        if (weightKg <= 0.0 || heightCm <= 0.0) return
        val safeAge = age.takeIf { it > 0 } ?: 26
        val bmi = StrengthCalculator.calculateBMI(weightKg, heightCm) ?: 0.0
        val bmr = computeMifflinBmr(gender, weightKg, heightCm, safeAge)
        val tdee = (bmr * activity).roundToInt()
        updateState {
            copy(
                gender = gender,
                age = safeAge,
                heightCm = heightCm,
                latestWeightKg = weightKg,
                activityMultiplier = activity,
                bmi = bmi,
                bmrCalories = bmr,
                tdeeCalories = tdee
            )
        }
    }

    private fun computeMifflinBmr(gender: String, weightKg: Double, heightCm: Double, age: Int): Int {
        val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age)
        return (if (gender == "female") base - 161.0 else base + 5.0).roundToInt().coerceAtLeast(1000)
    }
}
