package dev.neverpaid.health.core.storage

import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.domain.model.ActiveProgramBundle
import dev.neverpaid.health.domain.model.ActivityLogItem
import dev.neverpaid.health.domain.model.AthleteHabit
import dev.neverpaid.health.domain.model.BodyMeasurement
import dev.neverpaid.health.domain.model.FastingSession
import dev.neverpaid.health.domain.model.FocusTimerState
import dev.neverpaid.health.domain.model.MealLog
import dev.neverpaid.health.domain.model.PersistedRestTimerState
import dev.neverpaid.health.domain.model.ProgramComment
import dev.neverpaid.health.domain.model.ReadinessAssessment
import dev.neverpaid.health.domain.model.Routine
import dev.neverpaid.health.domain.model.TodoTask
import dev.neverpaid.health.domain.model.TrainingProgram
import dev.neverpaid.health.domain.model.UserProfileDto
import dev.neverpaid.health.domain.model.Workout
import dev.neverpaid.health.domain.repository.UserPreferencesData
import kotlinx.datetime.Instant
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object DudaLocalStorage {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
        coerceInputValues = true
    }

    private const val KEY_ACCESS_TOKEN = "np_access_token"
    private const val KEY_USER_PROFILE = "np_user_cache"
    private const val KEY_USER_PREFERENCES = "np_user_preferences_v2"
    private const val KEY_ACTIVE_WORKOUT = "neverpaid_active_workout_v2"
    private const val KEY_REST_TIMER = "np_rest_timer_v1"
    private const val KEY_FOCUS_TIMER = "np_focus_timer_state_v4"
    private const val KEY_FOCUS_ALARM_PRESET = "np_focus_alarm_preset_v1"
    private const val KEY_WATER_PREFIX = "np_water_"
    private const val KEY_WORKOUT_HISTORY = "np_workout_history_v2"
    private const val KEY_USER_ROUTINES = "np_user_routines_v2"
    private const val KEY_MEAL_LOGS = "np_meal_logs_v2"
    private const val KEY_TODOS_PREFIX = "np_todos_v2_"
    private const val KEY_BODY_MEASUREMENTS = "np_body_measurements_v2"
    private const val KEY_ACTIVE_PROGRAM_BUNDLE = "np_active_program_bundle_v2"
    private const val KEY_CUSTOM_PROGRAMS = "np_custom_programs_v2"
    private const val KEY_PROGRAM_COMMENTS_PREFIX = "np_prog_comments_v2_"
    private const val KEY_ATHLETE_HABITS = "np_athlete_habits_v1"
    private const val KEY_FASTING_SESSION = "np_fasting_session_v1"
    private const val KEY_READINESS_ASSESSMENT = "np_readiness_assessment_v1"
    private const val KEY_OFFLINE_TODOS_MASTER = "np_offline_todos_master_v1"
    private const val KEY_OFFLINE_ACTIVITY_LOGS_PREFIX = "np_offline_activity_logs_v1_"

    fun getAccessToken(): String? {
        val raw = PlatformBridge.getString(KEY_ACCESS_TOKEN)
        if (raw.isNullOrBlank() || raw == "offline-token") {
            return null
        }
        return raw
    }

    fun setAccessToken(token: String?) {
        if (token.isNullOrBlank() || token == "offline-token") {
            PlatformBridge.remove(KEY_ACCESS_TOKEN)
        } else {
            PlatformBridge.putString(KEY_ACCESS_TOKEN, token)
        }
    }

    fun getUserProfile(): UserProfileDto? {
        val str = PlatformBridge.getString(KEY_USER_PROFILE) ?: return null
        return try {
            json.decodeFromString<UserProfileDto>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setUserProfile(profile: UserProfileDto?) {
        if (profile == null) {
            PlatformBridge.remove(KEY_USER_PROFILE)
        } else {
            PlatformBridge.putString(KEY_USER_PROFILE, json.encodeToString(profile))
        }
    }

    fun getUserPreferences(): UserPreferencesData {
        val str = PlatformBridge.getString(KEY_USER_PREFERENCES) ?: return UserPreferencesData()
        return try {
            json.decodeFromString<UserPreferencesData>(str)
        } catch (_: Throwable) {
            UserPreferencesData()
        }
    }

    fun setUserPreferences(preferences: UserPreferencesData) {
        PlatformBridge.putString(KEY_USER_PREFERENCES, json.encodeToString(preferences))
    }

    fun getActiveWorkoutDraft(): Workout? {
        val str = PlatformBridge.getString(KEY_ACTIVE_WORKOUT) ?: return null
        return try {
            json.decodeFromString<Workout>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setActiveWorkoutDraft(workout: Workout?) {
        if (workout == null) {
            PlatformBridge.remove(KEY_ACTIVE_WORKOUT)
        } else {
            PlatformBridge.putString(KEY_ACTIVE_WORKOUT, json.encodeToString(workout))
        }
    }

    fun getFocusTimerState(): FocusTimerState {
        val savedPreset = getFocusAlarmPreset()
        val str = PlatformBridge.getString(KEY_FOCUS_TIMER) ?: return FocusTimerState(alarmPreset = savedPreset)
        return try {
            val decoded = json.decodeFromString<FocusTimerState>(str)
            decoded.copy(alarmPreset = decoded.alarmPreset.ifBlank { savedPreset })
        } catch (_: Throwable) {
            FocusTimerState(alarmPreset = savedPreset)
        }
    }

    fun getFocusAlarmPreset(): String {
        val raw = PlatformBridge.getString(KEY_FOCUS_ALARM_PRESET)?.lowercase()
        return when (raw) {
            "bell", "gong", "siren", "radar" -> raw
            else -> "radar"
        }
    }

    fun setFocusAlarmPreset(preset: String) {
        val clean = when (preset.lowercase()) {
            "bell", "gong", "siren", "radar" -> preset.lowercase()
            else -> "radar"
        }
        PlatformBridge.putString(KEY_FOCUS_ALARM_PRESET, clean)
    }

    fun setFocusTimerState(state: FocusTimerState?) {
        if (state == null || !state.isActive) {
            PlatformBridge.remove(KEY_FOCUS_TIMER)
        } else {
            PlatformBridge.putString(KEY_FOCUS_TIMER, json.encodeToString(state))
        }
    }

    fun getRestTimerState(): PersistedRestTimerState? {
        val str = PlatformBridge.getString(KEY_REST_TIMER) ?: return null
        return try {
            json.decodeFromString<PersistedRestTimerState>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setRestTimerState(state: PersistedRestTimerState?) {
        if (state == null || state.endEpochMs <= 0L) {
            PlatformBridge.remove(KEY_REST_TIMER)
        } else {
            PlatformBridge.putString(KEY_REST_TIMER, json.encodeToString(state))
        }
    }

    fun getCachedWater(date: String): Int {
        val str = PlatformBridge.getString(KEY_WATER_PREFIX + date) ?: return 0
        return str.toIntOrNull() ?: 0
    }

    fun setCachedWater(date: String, ml: Int) {
        PlatformBridge.putString(KEY_WATER_PREFIX + date, ml.toString())
    }

    // --- Permanent Local Offline-First Persistence ---

    fun getWorkoutHistory(): List<Workout> {
        val str = PlatformBridge.getString(KEY_WORKOUT_HISTORY) ?: return emptyList()
        return try {
            json.decodeFromString<List<Workout>>(str).map { w ->
                val finished = w.isFinished ||
                    w.status.lowercase() in setOf("completed", "finished") ||
                    !w.finishedAt.isNullOrBlank()
                val startMs = if (w.startTimeEpochMs > 0L) {
                    w.startTimeEpochMs
                } else {
                    runCatching { Instant.parse(w.startedAt.trim()).toEpochMilliseconds() }.getOrDefault(0L)
                }
                w.copy(isFinished = finished, startTimeEpochMs = startMs)
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setWorkoutHistory(list: List<Workout>) {
        PlatformBridge.putString(KEY_WORKOUT_HISTORY, json.encodeToString(list))
    }

    fun getUserRoutines(): List<Routine> {
        val str = PlatformBridge.getString(KEY_USER_ROUTINES) ?: return emptyList()
        return try {
            json.decodeFromString<List<Routine>>(str)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setUserRoutines(list: List<Routine>) {
        PlatformBridge.putString(KEY_USER_ROUTINES, json.encodeToString(list))
    }

    fun getMealLogs(): List<MealLog> {
        val str = PlatformBridge.getString(KEY_MEAL_LOGS) ?: return emptyList()
        return try {
            json.decodeFromString<List<MealLog>>(str)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setMealLogs(list: List<MealLog>) {
        PlatformBridge.putString(KEY_MEAL_LOGS, json.encodeToString(list))
    }

    fun getTodos(date: String): List<TodoTask>? {
        val str = PlatformBridge.getString(KEY_TODOS_PREFIX + date) ?: return null
        return try {
            json.decodeFromString<List<TodoTask>>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setTodos(date: String, list: List<TodoTask>) {
        PlatformBridge.putString(KEY_TODOS_PREFIX + date, json.encodeToString(list))
    }

    fun getBodyMeasurements(): List<BodyMeasurement> {
        val str = PlatformBridge.getString(KEY_BODY_MEASUREMENTS) ?: return emptyList()
        return try {
            json.decodeFromString<List<BodyMeasurement>>(str)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setBodyMeasurements(list: List<BodyMeasurement>) {
        PlatformBridge.putString(KEY_BODY_MEASUREMENTS, json.encodeToString(list))
    }

    fun getActiveProgramBundle(): ActiveProgramBundle? {
        val str = PlatformBridge.getString(KEY_ACTIVE_PROGRAM_BUNDLE) ?: return null
        return try {
            json.decodeFromString<ActiveProgramBundle>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setActiveProgramBundle(bundle: ActiveProgramBundle?) {
        if (bundle == null) {
            PlatformBridge.remove(KEY_ACTIVE_PROGRAM_BUNDLE)
        } else {
            PlatformBridge.putString(KEY_ACTIVE_PROGRAM_BUNDLE, json.encodeToString(bundle))
        }
    }

    fun getCustomPrograms(): List<TrainingProgram> {
        val str = PlatformBridge.getString(KEY_CUSTOM_PROGRAMS) ?: return emptyList()
        return try {
            json.decodeFromString<List<TrainingProgram>>(str)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setCustomPrograms(list: List<TrainingProgram>) {
        PlatformBridge.putString(KEY_CUSTOM_PROGRAMS, json.encodeToString(list))
    }

    fun getProgramComments(programId: String): List<ProgramComment>? {
        val str = PlatformBridge.getString(KEY_PROGRAM_COMMENTS_PREFIX + programId) ?: return null
        return try {
            json.decodeFromString<List<ProgramComment>>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setProgramComments(programId: String, list: List<ProgramComment>) {
        PlatformBridge.putString(KEY_PROGRAM_COMMENTS_PREFIX + programId, json.encodeToString(list))
    }

    fun getAthleteHabits(): List<AthleteHabit>? {
        val str = PlatformBridge.getString(KEY_ATHLETE_HABITS) ?: return null
        return try {
            json.decodeFromString<List<AthleteHabit>>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setAthleteHabits(list: List<AthleteHabit>) {
        PlatformBridge.putString(KEY_ATHLETE_HABITS, json.encodeToString(list))
    }

    fun getFastingSession(): FastingSession? {
        val str = PlatformBridge.getString(KEY_FASTING_SESSION) ?: return null
        return try {
            json.decodeFromString<FastingSession>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setFastingSession(session: FastingSession?) {
        if (session == null) {
            PlatformBridge.remove(KEY_FASTING_SESSION)
        } else {
            PlatformBridge.putString(KEY_FASTING_SESSION, json.encodeToString(session))
        }
    }

    fun getLatestReadinessAssessment(): ReadinessAssessment? {
        val str = PlatformBridge.getString(KEY_READINESS_ASSESSMENT) ?: return null
        return try {
            json.decodeFromString<ReadinessAssessment>(str)
        } catch (_: Throwable) {
            null
        }
    }

    fun setLatestReadinessAssessment(assessment: ReadinessAssessment?) {
        if (assessment == null) {
            PlatformBridge.remove(KEY_READINESS_ASSESSMENT)
        } else {
            PlatformBridge.putString(KEY_READINESS_ASSESSMENT, json.encodeToString(assessment))
        }
    }

    fun getOfflineTodosMaster(): List<TodoTask> {
        val str = PlatformBridge.getString(KEY_OFFLINE_TODOS_MASTER) ?: return emptyList()
        return try {
            json.decodeFromString<List<TodoTask>>(str)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setOfflineTodosMaster(list: List<TodoTask>) {
        PlatformBridge.putString(KEY_OFFLINE_TODOS_MASTER, json.encodeToString(list))
    }

    fun getOfflineActivityLogs(date: String): List<ActivityLogItem> {
        val str = PlatformBridge.getString(KEY_OFFLINE_ACTIVITY_LOGS_PREFIX + date) ?: return emptyList()
        return try {
            json.decodeFromString<List<ActivityLogItem>>(str)
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun setOfflineActivityLogs(date: String, list: List<ActivityLogItem>) {
        PlatformBridge.putString(KEY_OFFLINE_ACTIVITY_LOGS_PREFIX + date, json.encodeToString(list))
    }

    fun clearAuthSession() {
        setAccessToken(null)
        setUserProfile(null)
        setActiveWorkoutDraft(null)
        setRestTimerState(null)
        setFocusTimerState(null)
        setActiveProgramBundle(null)
        PlatformBridge.remove(KEY_USER_ROUTINES)
        PlatformBridge.remove(KEY_CUSTOM_PROGRAMS)
        PlatformBridge.remove(KEY_WORKOUT_HISTORY)
    }
}
