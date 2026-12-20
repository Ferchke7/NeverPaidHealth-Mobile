package dev.neverpaid.health.features.todo

import androidx.lifecycle.viewModelScope
import dev.neverpaid.health.core.i18n.getDudaStrings
import dev.neverpaid.health.core.mvi.BaseViewModel
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.core.storage.DudaLocalStorage
import dev.neverpaid.health.domain.model.DayCalendarItem
import dev.neverpaid.health.domain.model.SaveTodoRequestDto
import dev.neverpaid.health.domain.model.TodoTask
import dev.neverpaid.health.domain.repository.NeverPaidRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

class TodoViewModel(
    private val repository: NeverPaidRepository
) : BaseViewModel<TodoUiAction, TodoUiState, TodoUiEffect>(
    initialState = TodoUiState(isLoading = true)
) {

    init {
        val todayStr = PlatformBridge.formatDate(PlatformBridge.currentTimeMillis(), "yyyy-MM-dd")
        val days = generateCalendarDays(todayStr, todayStr)
        updateState {
            copy(
                selectedDate = todayStr,
                calendarDays = days
            )
        }
        observeTodoStreams()
        refreshRemoteTodos()
    }

    override fun onAction(action: TodoUiAction) {
        when (action) {
            is TodoUiAction.OnSetViewMode -> {
                updateState { copy(viewMode = action.mode) }
                if (action.mode == "log") {
                    launchGuarded(onError = { err -> sendError(err) }) { repository.getActivityLogs() }
                }
            }
            is TodoUiAction.OnSelectDate -> selectDate(action.date)
            is TodoUiAction.OnSelectCategoryFilter -> {
                updateState { copy(selectedCategoryFilter = action.category) }
                recomputeFilteredTasks()
            }
            is TodoUiAction.OnToggleTask -> toggleTask(action.taskId)
            is TodoUiAction.OnDeleteTask -> deleteTask(action.taskId)
            is TodoUiAction.OnOpenTaskModal -> {
                updateState { copy(isTaskModalOpen = true, editingTask = action.task) }
            }
            TodoUiAction.OnCloseTaskModal -> {
                updateState { copy(isTaskModalOpen = false, editingTask = null) }
            }
            is TodoUiAction.OnSaveTask -> saveTask(action.request, action.editingId)
            is TodoUiAction.OnStartFocusTimer -> {
                val task = action.task
                if (task != null) {
                    repository.startFocusForTodo(task)
                } else {
                    repository.startQuickFocusSession(
                        title = "Фокус-сессия атлета",
                        targetMinutes = 25
                    )
                }
            }
            is TodoUiAction.OnSelectFocusCardMode -> {
                updateState { copy(selectedFocusMode = action.mode, selectedFocusPhase = "work") }
                if (currentState.focusTimer.isActive) {
                    repository.setFocusMode(action.mode)
                    if (action.mode == "target_timer") {
                        repository.setFocusTargetMinutes(15)
                    }
                }
            }
            is TodoUiAction.OnSelectFocusCardPhase -> {
                updateState { copy(selectedFocusMode = "pomodoro", selectedFocusPhase = action.phase) }
                if (currentState.focusTimer.isActive) {
                    val mins = if (action.phase == "short_break") 5 else 25
                    repository.setFocusPhase(action.phase, mins)
                }
            }
            TodoUiAction.OnStartOrResumeFocusCard -> {
                val ft = currentState.focusTimer
                if (ft.isActive) {
                    repository.resumeFocusTimer()
                } else {
                    val mode = currentState.selectedFocusMode
                    val phase = currentState.selectedFocusPhase
                    val mins = when {
                        mode == "target_timer" -> 15
                        mode == "pomodoro" && phase == "short_break" -> 5
                        else -> 25
                    }
                    repository.startQuickFocusSession(
                        title = "",
                        targetMinutes = mins,
                        mode = mode
                    )
                    if (mode == "pomodoro" && phase != "work") {
                        repository.setFocusPhase(phase, mins)
                        repository.resumeFocusTimer()
                    }
                    repository.setFocusModalOpen(false)
                }
            }
            TodoUiAction.OnPauseFocusCard -> repository.pauseFocusTimer()
            TodoUiAction.OnResetFocusCard -> repository.discardFocusTimer()
            is TodoUiAction.OnToggleFocusSound -> repository.setFocusSoundEnabled(action.enabled)
            is TodoUiAction.OnSelectFocusAlarmPreset -> repository.previewFocusAlarm(action.preset)
            TodoUiAction.OnPreviewFocusAlarm -> {
                val preset = currentState.focusTimer.alarmPreset
                repository.previewFocusAlarm(preset)
            }
            TodoUiAction.OnStopFocusAlarm -> repository.stopFocusAlarm()
            TodoUiAction.OnRefresh -> refreshRemoteTodos()
        }
    }

    private fun observeTodoStreams() {
        launchGuarded(onError = {}) {
            repository.getFocusTimerState().collect { ft ->
                updateState { copy(focusTimer = ft) }
            }
        }
        launchGuarded(onError = {}) {
            repository.observeFocusAlarmRinging().collect { ringing ->
                updateState { copy(isFocusAlarmRinging = ringing) }
            }
        }
        combine(
            repository.observeAllTodos(),
            repository.observeActivityLogs(),
            repository.getWorkoutHistory()
        ) { allTodos, logs, workouts ->
            Triple(allTodos, logs, workouts)
        }.also { flow ->
            flow.combine(state) { (allTodos, logs, workouts), s ->
                val date = s.selectedDate
                val forDate = allTodos.filter { t ->
                    t.repeatDaily || t.scheduledDate.isBlank() || t.scheduledDate.take(10) == date
                }
                val filtered = if (s.selectedCategoryFilter == "all") {
                    forDate
                } else {
                    forDate.filter { it.category.equals(s.selectedCategoryFilter, ignoreCase = true) }
                }
                val completed = forDate.count { it.isCompletedOn(date) }
                val highRemaining = forDate.count {
                    !it.isCompletedOn(date) && it.priority.equals("high", ignoreCase = true)
                }
                updateState {
                    copy(
                        allTasks = allTodos,
                        tasksForSelectedDate = filtered,
                        activityLogs = logs,
                        workouts = workouts,
                        completedCount = completed,
                        totalCount = forDate.size,
                        highPriorityRemaining = highRemaining,
                        isLoading = false
                    )
                }
            }.launchIn(viewModelScope)
        }
    }

    private fun recomputeFilteredTasks() {
        val date = currentState.selectedDate
        val forDate = currentState.allTasks.filter { t ->
            t.repeatDaily || t.scheduledDate.isBlank() || t.scheduledDate.take(10) == date
        }
        val filtered = if (currentState.selectedCategoryFilter == "all") {
            forDate
        } else {
            forDate.filter { it.category.equals(currentState.selectedCategoryFilter, ignoreCase = true) }
        }
        updateState {
            copy(
                tasksForSelectedDate = filtered,
                completedCount = forDate.count { it.isCompletedOn(date) },
                totalCount = forDate.size,
                highPriorityRemaining = forDate.count { !it.isCompletedOn(date) && it.priority.equals("high", ignoreCase = true) }
            )
        }
    }

    private fun refreshRemoteTodos() {
        val date = currentState.selectedDate.ifBlank {
            PlatformBridge.formatDate(PlatformBridge.currentTimeMillis(), "yyyy-MM-dd")
        }
        launchGuarded(
            onError = { updateState { copy(isLoading = false) } }
        ) {
            repository.refreshTodos(date)
            repository.getActivityLogs(date)
            updateState { copy(isLoading = false) }
        }
    }

    private fun selectDate(date: String) {
        val todayStr = PlatformBridge.formatDate(PlatformBridge.currentTimeMillis(), "yyyy-MM-dd")
        val days = generateCalendarDays(todayStr, date)
        updateState {
            copy(
                selectedDate = date,
                calendarDays = days
            )
        }
        recomputeFilteredTasks()
        launchGuarded(onError = {}) {
            repository.refreshTodos(date)
            repository.getActivityLogs(date)
        }
    }

    private fun toggleTask(taskId: String) {
        val date = currentState.selectedDate
        val task = currentState.allTasks.find { it.id == taskId } ?: return
        val willBeCompleted = !task.isCompletedOn(date)

        launchGuarded(onError = { err -> sendError(err) }) {
            repository.toggleTodo(taskId, date)
            if (willBeCompleted) {
                sendEffect(TodoUiEffect.TriggerHaptic)
            }
        }
    }

    private fun deleteTask(taskId: String) {
        launchGuarded(onError = { err -> sendError(err) }) {
            repository.deleteTodo(taskId)
        }
    }

    private fun saveTask(request: SaveTodoRequestDto, editingId: String?) {
        updateState { copy(isTaskModalOpen = false, editingTask = null) }
        launchGuarded(onError = { err -> sendError(err) }) {
            val lang = getDudaStrings(DudaLocalStorage.getUserPreferences().languageCode).languageCode
            if (!editingId.isNullOrBlank()) {
                repository.updateTodo(editingId, request)
                val msg = when (lang) {
                    "uz" -> "Vazifa yangilandi"
                    "en" -> "Task updated"
                    else -> "Задача обновлена"
                }
                sendEffect(TodoUiEffect.ShowToast(msg))
            } else {
                val task = TodoTask(
                    id = PlatformBridge.generateUuid(),
                    title = request.title,
                    description = request.notes,
                    category = request.category,
                    priority = request.priority,
                    scheduledDate = request.scheduledDate,
                    startTime = request.scheduledTime.ifBlank { null },
                    durationMinutes = request.durationMinutes,
                    isRecurring = request.repeatDaily,
                    recurrencePattern = if (request.repeatDaily) "daily" else "none"
                )
                repository.addTodo(task)
                val msg = when (lang) {
                    "uz" -> "Vazifa qo'shildi"
                    "en" -> "Task added"
                    else -> "Задача добавлена"
                }
                sendEffect(TodoUiEffect.ShowToast(msg))
            }
        }
    }

    private fun generateCalendarDays(todayDateStr: String, selectedDateStr: String): List<DayCalendarItem> {
        val lang = getDudaStrings(DudaLocalStorage.getUserPreferences().languageCode).languageCode
        val anchorDate = runCatching { LocalDate.parse(selectedDateStr.take(10)) }
            .getOrElse {
                runCatching { LocalDate.parse(todayDateStr.take(10)) }.getOrNull()
            }

        if (anchorDate == null) {
            val now = PlatformBridge.currentTimeMillis()
            val dayMs = 86400000L
            return (-3..3).map { offset ->
                val dateEpoch = now + (offset * dayMs)
                val dateStr = PlatformBridge.formatDate(dateEpoch, "yyyy-MM-dd")
                DayCalendarItem(
                    dateString = dateStr,
                    dayName = PlatformBridge.formatDate(dateEpoch, "EEE").uppercase(),
                    dayNumber = PlatformBridge.formatDate(dateEpoch, "d"),
                    isToday = dateStr == todayDateStr,
                    isSelected = dateStr == selectedDateStr
                )
            }
        }

        return (-3..3).map { offset ->
            val d = if (offset >= 0) anchorDate.plus(offset, DateTimeUnit.DAY) else anchorDate.minus(-offset, DateTimeUnit.DAY)
            val dateStr = d.toString()
            val shortDay = when (d.dayOfWeek) {
                DayOfWeek.MONDAY -> when (lang) { "uz" -> "DU"; "en" -> "MO"; else -> "ПН" }
                DayOfWeek.TUESDAY -> when (lang) { "uz" -> "SE"; "en" -> "TU"; else -> "ВТ" }
                DayOfWeek.WEDNESDAY -> when (lang) { "uz" -> "CH"; "en" -> "WE"; else -> "СР" }
                DayOfWeek.THURSDAY -> when (lang) { "uz" -> "PA"; "en" -> "TH"; else -> "ЧТ" }
                DayOfWeek.FRIDAY -> when (lang) { "uz" -> "JU"; "en" -> "FR"; else -> "ПТ" }
                DayOfWeek.SATURDAY -> when (lang) { "uz" -> "SH"; "en" -> "SA"; else -> "СБ" }
                DayOfWeek.SUNDAY -> when (lang) { "uz" -> "YA"; "en" -> "SU"; else -> "ВС" }
                else -> ""
            }
            DayCalendarItem(
                dateString = dateStr,
                dayName = shortDay,
                dayNumber = d.dayOfMonth.toString(),
                isToday = dateStr == todayDateStr,
                isSelected = dateStr == selectedDateStr
            )
        }
    }
}
