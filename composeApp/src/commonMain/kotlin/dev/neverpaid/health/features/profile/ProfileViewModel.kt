package dev.neverpaid.health.features.profile

import dev.neverpaid.health.core.mvi.BaseViewModel
import dev.neverpaid.health.domain.repository.NeverPaidRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first

class ProfileViewModel(
    private val repository: NeverPaidRepository
) : BaseViewModel<ProfileUiAction, ProfileUiState, ProfileUiEffect>(
    initialState = ProfileUiState()
) {

    init {
        observeProfileAndPreferences()
        refreshData()
    }

    override fun onAction(action: ProfileUiAction) {
        when (action) {
            ProfileUiAction.OnRefresh -> refreshData()
            is ProfileUiAction.OnSelectLanguage -> {
                updatePrefs { copy(languageCode = action.languageCode) }
            }
            is ProfileUiAction.OnToggleDarkTheme -> {
                updatePrefs { copy(isDarkTheme = action.isDark) }
            }
            is ProfileUiAction.OnToggleUnits -> {
                updatePrefs { copy(useKilograms = action.useKg) }
            }
            is ProfileUiAction.OnSelectDefaultRest -> {
                updatePrefs { copy(defaultRestSeconds = action.seconds) }
            }
            is ProfileUiAction.OnToggleSound -> {
                updatePrefs { copy(soundAlertsEnabled = action.enabled) }
            }
            is ProfileUiAction.OnToggleVibration -> {
                updatePrefs { copy(vibrationEnabled = action.enabled) }
            }
            is ProfileUiAction.OnUpdateCalorieTarget -> {
                updateState { copy(calorieTargetInput = action.value.filter { it.isDigit() }) }
            }
            is ProfileUiAction.OnUpdateProteinTarget -> {
                updateState { copy(proteinTargetInput = action.value.filter { it.isDigit() }) }
            }
            is ProfileUiAction.OnUpdateCarbsTarget -> {
                updateState { copy(carbsTargetInput = action.value.filter { it.isDigit() }) }
            }
            is ProfileUiAction.OnUpdateFatsTarget -> {
                updateState { copy(fatsTargetInput = action.value.filter { it.isDigit() }) }
            }
            is ProfileUiAction.OnUpdateWaterGoal -> {
                updateState { copy(waterGoalInput = action.value.filter { it.isDigit() }) }
            }
            ProfileUiAction.OnSaveMacroTargets -> saveMacroTargets()
            is ProfileUiAction.OnSelectFeedbackFilter -> {
                updateState { copy(selectedFeedbackFilter = action.filter) }
            }
            ProfileUiAction.OnOpenFeedbackModal -> {
                updateState {
                    copy(
                        isFeedbackModalOpen = true,
                        feedbackCategory = "idea",
                        feedbackRating = 5,
                        feedbackMessage = "",
                        errorMessage = null
                    )
                }
            }
            ProfileUiAction.OnCloseFeedbackModal -> {
                updateState { copy(isFeedbackModalOpen = false) }
            }
            is ProfileUiAction.OnSelectFeedbackCategory -> {
                updateState { copy(feedbackCategory = action.category) }
            }
            is ProfileUiAction.OnSelectFeedbackRating -> {
                updateState { copy(feedbackRating = action.rating.coerceIn(1, 5)) }
            }
            is ProfileUiAction.OnUpdateFeedbackMessage -> {
                updateState { copy(feedbackMessage = action.message) }
            }
            ProfileUiAction.OnSubmitFeedback -> submitFeedback()
            is ProfileUiAction.OnToggleFeedbackUpvote -> toggleUpvote(action.feedbackId)
            ProfileUiAction.OnLogoutClick -> logout()
            ProfileUiAction.OnDismissMessages -> {
                updateState { copy(errorMessage = null, successMessage = null) }
            }
        }
    }

    private fun observeProfileAndPreferences() {
        updateState { copy(isGuest = repository.isGuestUser()) }

        launchGuarded(onError = { err -> sendError(err) }) {
            repository.getUserPreferences().collectLatest { prefs ->
                updateState {
                    copy(
                        languageCode = prefs.languageCode,
                        isDarkTheme = prefs.darkTheme,
                        useKilograms = prefs.useKilograms,
                        defaultRestSeconds = prefs.defaultRestSeconds,
                        soundAlertsEnabled = prefs.soundAlertsEnabled,
                        vibrationEnabled = prefs.vibrationEnabled,
                        calorieTargetInput = prefs.calorieTarget.toString(),
                        proteinTargetInput = prefs.proteinTargetG.toString(),
                        carbsTargetInput = prefs.carbsTargetG.toString(),
                        fatsTargetInput = prefs.fatsTargetG.toString(),
                        waterGoalInput = prefs.waterGoalMl.toString()
                    )
                }
            }
        }

        launchGuarded(onError = { err -> sendError(err) }) {
            repository.getCurrentUser().collectLatest { user ->
                if (user != null) {
                    updateState {
                        copy(
                            user = user,
                            userName = user.name.ifBlank { "Атлет" },
                            userEmail = user.email
                        )
                    }
                }
            }
        }
    }

    private fun refreshData() {
        launchGuarded(
            onError = { err ->
                updateState { copy(isLoading = false, errorMessage = err.message) }
            }
        ) {
            updateState { copy(isLoading = true, errorMessage = null) }
            val stats = runCatching { repository.getPlatformStats() }.getOrDefault(currentState.platformStats)
            val feedbacks = runCatching { repository.getFeedbackList() }.getOrDefault(currentState.feedbackList)
            updateState {
                copy(
                    isLoading = false,
                    platformStats = stats,
                    feedbackList = feedbacks
                )
            }
        }
    }

    private fun saveMacroTargets() {
        val state = currentState
        val cal = state.calorieTargetInput.toIntOrNull()?.coerceIn(800, 10000) ?: 2400
        val p = state.proteinTargetInput.toIntOrNull()?.coerceIn(20, 600) ?: 175
        val c = state.carbsTargetInput.toIntOrNull()?.coerceIn(20, 1000) ?: 250
        val f = state.fatsTargetInput.toIntOrNull()?.coerceIn(10, 400) ?: 75
        val water = state.waterGoalInput.toIntOrNull()?.coerceIn(500, 10000) ?: 2500

        launchGuarded(
            onError = { err ->
                updateState { copy(errorMessage = err.message) }
            }
        ) {
            val currentPrefs = repository.getUserPreferences().first()
            repository.updatePreferences(
                currentPrefs.copy(
                    calorieTarget = cal,
                    proteinTargetG = p,
                    carbsTargetG = c,
                    fatsTargetG = f,
                    waterGoalMl = water
                )
            )
            repository.updateUserStatsLocal {
                it.copy(
                    targetCalories = cal,
                    targetProteinG = p,
                    targetCarbsG = c,
                    targetFatG = f
                )
            }
            val savedMsg = when (state.languageCode.lowercase()) {
                "uz" -> "Sozlamalar va maqsadlar saqlandi"
                "en" -> "Settings and goals saved"
                else -> "Настройки и цели сохранены"
            }
            updateState { copy(successMessage = savedMsg, errorMessage = null) }
        }
    }

    private fun submitFeedback() {
        val state = currentState
        val msg = state.feedbackMessage.trim()
        if (msg.isBlank()) {
            val emptyErr = when (state.languageCode.lowercase()) {
                "uz" -> "Fikr yoki taklifingizni yozing"
                "en" -> "Please enter your feedback or idea"
                else -> "Напишите ваш отзыв или предложение"
            }
            updateState { copy(errorMessage = emptyErr) }
            return
        }

        launchGuarded(
            onError = { err ->
                updateState {
                    copy(
                        isSubmittingFeedback = false,
                        errorMessage = err.message ?: "Ошибка отправки отзыва"
                    )
                }
            }
        ) {
            updateState { copy(isSubmittingFeedback = true, errorMessage = null) }
            val created = repository.submitFeedback(
                category = state.feedbackCategory.ifBlank { "idea" },
                title = msg.take(60),
                description = msg,
                rating = state.feedbackRating.coerceIn(1, 5)
            )
            val thanksMsg = when (state.languageCode.lowercase()) {
                "uz" -> "Fikringiz uchun rahmat!"
                "en" -> "Thank you for your feedback!"
                else -> "Спасибо за ваш отзыв!"
            }
            updateState {
                copy(
                    isSubmittingFeedback = false,
                    isFeedbackModalOpen = false,
                    feedbackMessage = "",
                    feedbackList = listOf(created) + feedbackList,
                    successMessage = thanksMsg
                )
            }
        }
    }

    private fun toggleUpvote(feedbackId: String) {
        launchGuarded(
            onError = { err ->
                updateState { copy(errorMessage = err.message) }
            }
        ) {
            repository.upvoteFeedback(feedbackId)
            val updated = runCatching { repository.getFeedbackList() }.getOrDefault(currentState.feedbackList)
            updateState { copy(feedbackList = updated) }
        }
    }

    private fun logout() {
        launchGuarded(onError = { err -> sendError(err) }) {
            repository.logout()
            sendEffect(ProfileUiEffect.NavigateToAuth)
        }
    }

    private fun updatePrefs(modify: ProfileUiState.() -> ProfileUiState) {
        val updated = modify(currentState)
        updateState { updated }

        launchGuarded(onError = { err -> sendError(err) }) {
            val currentPrefs = repository.getUserPreferences().first()
            repository.updatePreferences(
                currentPrefs.copy(
                    useKilograms = updated.useKilograms,
                    defaultRestSeconds = updated.defaultRestSeconds,
                    soundAlertsEnabled = updated.soundAlertsEnabled,
                    vibrationEnabled = updated.vibrationEnabled,
                    languageCode = updated.languageCode,
                    darkTheme = updated.isDarkTheme
                )
            )
        }
    }
}
