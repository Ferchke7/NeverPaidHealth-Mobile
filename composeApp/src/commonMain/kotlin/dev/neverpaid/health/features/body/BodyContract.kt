package dev.neverpaid.health.features.body

import dev.neverpaid.health.core.mvi.UiAction
import dev.neverpaid.health.core.mvi.UiEffect
import dev.neverpaid.health.core.mvi.UiState
import dev.neverpaid.health.domain.model.BodyMeasurement

data class BodyUiState(
    val measurements: List<BodyMeasurement> = emptyList(),
    val latestWeightKg: Double = 0.0,
    val startWeightKg: Double = 0.0,
    val targetWeightKg: Double? = null,
    val movingAverage7DayKg: Double? = null,
    val heightCm: Double = 0.0,
    val age: Int = 0,
    val gender: String = "male",
    val activityMultiplier: Double = 1.55,
    val bmi: Double = 0.0,
    val bmrCalories: Int = 0,
    val tdeeCalories: Int = 0,
    val calorieTarget: Int = 2500,
    val showBmiCalculator: Boolean = false,
    val isAddDialogOpen: Boolean = false,
    val isTargetWeightModalOpen: Boolean = false,
    val isLoading: Boolean = false
) : UiState

sealed interface BodyUiAction : UiAction {
    data object OnOpenAddDialog : BodyUiAction
    data object OnDismissAddDialog : BodyUiAction
    data class OnSaveFullMeasurement(
        val weightKg: Double,
        val heightCm: Double,
        val bodyFatPct: Double?,
        val waistCm: Double?,
        val chestCm: Double?,
        val bicepsCm: Double?,
        val notes: String,
        val neckCm: Double? = null,
        val hipCm: Double? = null,
        val shouldersCm: Double? = null,
        val wristCm: Double? = null,
        val ankleCm: Double? = null,
        val thighsCm: Double? = null,
        val calvesCm: Double? = null
    ) : BodyUiAction
    data class OnDeleteMeasurement(val loggedDate: String) : BodyUiAction
    data object OnToggleBmiCalculator : BodyUiAction
    data class OnUpdateBmiParams(
        val gender: String,
        val age: Int,
        val heightCm: Double,
        val weightKg: Double,
        val activityMultiplier: Double
    ) : BodyUiAction
    data object OnOpenTargetWeightModal : BodyUiAction
    data object OnCloseTargetWeightModal : BodyUiAction
    data class OnSaveTargetWeight(val targetKg: Double?) : BodyUiAction
    data class OnSaveBodyAndCalorieGoals(val targetKg: Double?, val calorieTarget: Int?) : BodyUiAction
}

sealed interface BodyUiEffect : UiEffect {
    data class ShowToast(val message: String) : BodyUiEffect
}
