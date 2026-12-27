package dev.neverpaid.health.core.network

import dev.neverpaid.health.core.error.AppError
import dev.neverpaid.health.core.error.AppErrorType
import dev.neverpaid.health.core.storage.DudaLocalStorage
import dev.neverpaid.health.domain.model.ActiveProgramBundle
import dev.neverpaid.health.domain.model.ActivityLogItem
import dev.neverpaid.health.domain.model.AnalyzePhotoRequestDto
import dev.neverpaid.health.domain.model.AthleteProfile
import dev.neverpaid.health.domain.model.AuthResponseDto
import dev.neverpaid.health.domain.model.BodyMeasurement
import dev.neverpaid.health.domain.model.BodyTrendResponseDto
import dev.neverpaid.health.domain.model.ChatMessage
import dev.neverpaid.health.domain.model.CoachChatHistoryItemDto
import dev.neverpaid.health.domain.model.CoachChatRequestDto
import dev.neverpaid.health.domain.model.CoachChatResponseDto
import dev.neverpaid.health.domain.model.CoachInsight
import dev.neverpaid.health.domain.model.CommentUpvoteResponseDto
import dev.neverpaid.health.domain.model.CreateFeedbackRequestDto
import dev.neverpaid.health.domain.model.DailyNutritionSummaryDto
import dev.neverpaid.health.domain.model.DailyScheduleResponseDto
import dev.neverpaid.health.domain.model.DayProgressStats
import dev.neverpaid.health.domain.model.EstimateTextFoodRequestDto
import dev.neverpaid.health.domain.model.Exercise
import dev.neverpaid.health.domain.model.ExerciseHistoryResponseDto
import dev.neverpaid.health.domain.model.ExerciseRecordGroupDto
import dev.neverpaid.health.domain.model.FeedbackReport
import dev.neverpaid.health.domain.model.FinishWorkoutRequestDto
import dev.neverpaid.health.domain.model.GoogleAuthRequestDto
import dev.neverpaid.health.domain.model.InstallProgramRequestDto
import dev.neverpaid.health.domain.model.LikeStatusResponseDto
import dev.neverpaid.health.domain.model.LogFocusSessionRequestDto
import dev.neverpaid.health.domain.model.MealAnalysisResult
import dev.neverpaid.health.domain.model.MealLog
import dev.neverpaid.health.domain.model.PlatformStats
import dev.neverpaid.health.domain.model.PostProgramCommentRequestDto
import dev.neverpaid.health.domain.model.PreviousPerformanceResponseDto
import dev.neverpaid.health.domain.model.ProgramComment
import dev.neverpaid.health.domain.model.PublishProgramRequestDto
import dev.neverpaid.health.domain.model.Routine
import dev.neverpaid.health.domain.model.SaveBodyLogRequestDto
import dev.neverpaid.health.domain.model.SaveExerciseRequestDto
import dev.neverpaid.health.domain.model.SaveMealRequestDto
import dev.neverpaid.health.domain.model.SaveProgramRequestDto
import dev.neverpaid.health.domain.model.SaveRoutineRequestDto
import dev.neverpaid.health.domain.model.SaveTodoRequestDto
import dev.neverpaid.health.domain.model.SaveWaterRequestDto
import dev.neverpaid.health.domain.model.SetActiveProgramRequestDto
import dev.neverpaid.health.domain.model.StartWorkoutRequestDto
import dev.neverpaid.health.domain.model.TodoTask
import dev.neverpaid.health.domain.model.TrainingProgram
import dev.neverpaid.health.domain.model.UpdateProfileMeRequestDto
import dev.neverpaid.health.domain.model.UpdateUnitPreferenceRequestDto
import dev.neverpaid.health.domain.model.UpdateWorkoutRequestDto
import dev.neverpaid.health.domain.model.UserProfileDto
import dev.neverpaid.health.domain.model.UserProgram
import dev.neverpaid.health.domain.model.WaterLogDto
import dev.neverpaid.health.domain.model.Workout
import dev.neverpaid.health.domain.model.WorkoutsListResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToInt

@Serializable
private data class RemoteTodoDto(
    @SerialName("id") val id: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("title") val title: String = "",
    @SerialName("description") val description: String = "",
    @SerialName("category") val category: String = "work",
    @SerialName("priority") val priority: String = "medium",
    @SerialName("event_type") val eventType: String = "task",
    @SerialName("start_date") val startDate: String = "",
    @SerialName("end_date") val endDate: String = "",
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("target_duration_minutes") val targetDurationMinutes: Int = 30,
    @SerialName("total_spent_minutes") val totalSpentMinutes: Int = 0,
    @SerialName("status") val status: String = "pending",
    @SerialName("completed_at") val completedAt: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
private data class RemoteSaveTodoRequestDto(
    @SerialName("title") val title: String,
    @SerialName("description") val description: String = "",
    @SerialName("category") val category: String = "work",
    @SerialName("priority") val priority: String = "medium",
    @SerialName("event_type") val eventType: String = "task",
    @SerialName("start_date") val startDate: String = "",
    @SerialName("end_date") val endDate: String = "",
    @SerialName("start_time") val startTime: String? = null,
    @SerialName("end_time") val endTime: String? = null,
    @SerialName("target_duration_minutes") val targetDurationMinutes: Int = 30
)

@Serializable
private data class RemoteDayProgressDto(
    @SerialName("todo_id") val todoId: String = "",
    @SerialName("day") val day: String = "",
    @SerialName("status") val status: String = "pending",
    @SerialName("spent_minutes") val spentMinutes: Int = 0
)

@Serializable
private data class RemoteDailyScheduleDto(
    @SerialName("date") val date: String = "",
    @SerialName("total_tasks") val totalTasks: Int = 0,
    @SerialName("completed_tasks") val completedTasks: Int = 0,
    @SerialName("total_planned_minutes") val totalPlannedMinutes: Int = 0,
    @SerialName("total_spent_minutes") val totalSpentMinutes: Int = 0,
    @SerialName("todos") val todos: List<RemoteTodoDto> = emptyList(),
    @SerialName("recent_logs") val recentLogs: List<ActivityLogItem> = emptyList(),
    @SerialName("day_progress") val dayProgress: List<RemoteDayProgressDto> = emptyList()
)

private fun normalizeRemoteProfile(remote: UserProfileDto, cached: UserProfileDto?): UserProfileDto {
    return remote.copy(
        heightCm = remote.heightCm ?: cached?.heightCm,
        weightKg = remote.weightKg ?: cached?.weightKg,
        targetWeightKg = remote.targetWeightKg ?: cached?.targetWeightKg,
        age = remote.age ?: cached?.age,
        waterGoalMl = remote.waterGoalMl ?: cached?.waterGoalMl,
        barWeightKg = remote.barWeightKg ?: cached?.barWeightKg,
        gender = remote.gender.ifBlank { cached?.gender ?: "male" },
        dietGoal = cached?.dietGoal ?: remote.dietGoal,
        targetCalories = remote.calorieTarget ?: cached?.targetCalories ?: remote.targetCalories,
        targetProteinG = remote.proteinTargetG?.roundToInt() ?: cached?.targetProteinG ?: remote.targetProteinG,
        targetCarbsG = remote.carbsTargetG?.roundToInt() ?: cached?.targetCarbsG ?: remote.targetCarbsG,
        targetFatG = remote.fatTargetG?.roundToInt() ?: cached?.targetFatG ?: remote.targetFatG
    )
}

private fun RemoteTodoDto.toDomain(
    queryDate: String = "",
    dayProgress: List<RemoteDayProgressDto> = emptyList()
): TodoTask {
    val recurring = eventType.equals("habit", ignoreCase = true)
    val completedDates = buildSet {
        dayProgress.forEach { dp ->
            if (dp.todoId == id && dp.status == "completed" && dp.day.isNotBlank()) {
                add(dp.day)
            }
        }
        if (status == "completed" && queryDate.isNotBlank()) {
            add(queryDate)
        }
    }.toList()
    return TodoTask(
        id = id,
        userId = userId,
        title = title,
        description = description,
        category = category,
        priority = priority,
        status = status,
        scheduledDate = startDate.ifBlank { queryDate },
        startTime = startTime,
        endTime = endTime,
        durationMinutes = targetDurationMinutes.coerceAtLeast(1),
        spentMinutes = totalSpentMinutes,
        isRecurring = recurring,
        recurrencePattern = if (recurring) "daily" else "none",
        completedAt = completedAt,
        createdAt = createdAt,
        completedDates = completedDates
    )
}

private fun SaveTodoRequestDto.toRemote(): RemoteSaveTodoRequestDto {
    val effectiveDate = scheduledDate
    return RemoteSaveTodoRequestDto(
        title = title,
        description = description,
        category = category,
        priority = priority,
        eventType = if (isRecurring || recurrencePattern == "daily") "habit" else "task",
        startDate = effectiveDate,
        endDate = effectiveDate,
        startTime = startTime,
        endTime = endTime,
        targetDurationMinutes = durationMinutes
    )
}

private fun RemoteDailyScheduleDto.toDomain(): DailyScheduleResponseDto {
    val grouped = dayProgress.groupBy { it.day }
    val progressMap = grouped.mapValues { (day, entries) ->
        val done = entries.count { it.status == "completed" }
        val total = if (day == date) maxOf(entries.size, totalTasks) else entries.size
        DayProgressStats(
            totalTasks = total,
            completedTasks = done,
            completionPercent = if (total > 0) (done * 100) / total else 0
        )
    }
    return DailyScheduleResponseDto(
        date = date,
        totalTasks = totalTasks,
        completedTasks = completedTasks,
        totalPlannedMinutes = totalPlannedMinutes,
        totalSpentMinutes = totalSpentMinutes,
        todos = todos.map { it.toDomain(queryDate = date, dayProgress = dayProgress) },
        recentLogs = recentLogs,
        dayProgress = progressMap
    )
}

@Serializable
internal data class ProblemDetailsDto(
    @SerialName("type") val type: String? = null,
    @SerialName("title") val title: String? = null,
    @SerialName("status") val status: Int? = null,
    @SerialName("detail") val detail: String? = null,
    @SerialName("error") val error: String? = null,
    @SerialName("message") val message: String? = null
)

class DudaApiClient(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        explicitNulls = false
        coerceInputValues = true
    }
) {
    companion object {
        const val PRODUCTION_GOOGLE_CLIENT_ID =
            "1034181863686-fpvbt3vqdv82rmuo93ftep40c04t3tb6.apps.googleusercontent.com"
    }

    var onUnauthorized: (() -> Unit)? = null

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
    }

    private fun baseUrl(): String {
        return DudaLocalStorage.getUserPreferences().serverUrl.trimEnd('/')
    }

    private fun language(): String {
        return DudaLocalStorage.getUserPreferences().languageCode
    }

    private fun token(): String? {
        return DudaLocalStorage.getAccessToken()
    }

    private suspend inline fun <reified T> handleResponse(response: HttpResponse): T {
        if (response.status == HttpStatusCode.Unauthorized) {
            DudaLocalStorage.clearAuthSession()
            onUnauthorized?.invoke()
            throw AppError(
                message = "Сессия истекла или требуется вход через Google (401)",
                type = AppErrorType.Network
            )
        }

        if (response.status.isSuccess()) {
            if (response.status == HttpStatusCode.NoContent) {
                return Unit as T
            }
            return response.body<T>()
        }

        val errorBody = response.bodyAsText()
        val problem = try {
            json.decodeFromString<ProblemDetailsDto>(errorBody)
        } catch (_: Exception) {
            null
        }

        val message = problem?.detail
            ?: problem?.error
            ?: problem?.message
            ?: problem?.title
            ?: "Ошибка сервера (${response.status.value})"
        throw AppError(message = message, type = AppErrorType.Server)
    }

    // ========================================================================
    // 1. AUTH & PROFILE (/auth/google, /auth/logout, /me, /profile/unit-preference)
    // ========================================================================

    suspend fun authenticateGoogle(idToken: String): AuthResponseDto {
        val response = client.post("${baseUrl()}/auth/google") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            setBody(GoogleAuthRequestDto(idToken = idToken))
        }
        val authResult = handleResponse<AuthResponseDto>(response)
        val normalizedUser = normalizeRemoteProfile(authResult.user, DudaLocalStorage.getUserProfile())
        DudaLocalStorage.setAccessToken(authResult.accessToken)
        DudaLocalStorage.setUserProfile(normalizedUser)
        return authResult.copy(user = normalizedUser)
    }

    suspend fun getMe(): UserProfileDto {
        val response = client.get("${baseUrl()}/me") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        val remoteProfile = handleResponse<UserProfileDto>(response)
        val cached = DudaLocalStorage.getUserProfile()
        val merged = normalizeRemoteProfile(remoteProfile, cached)
        DudaLocalStorage.setUserProfile(merged)
        return merged
    }

    suspend fun updateUnitPreference(unitPreference: String): UserProfileDto {
        val response = client.put("${baseUrl()}/profile/unit-preference") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(UpdateUnitPreferenceRequestDto(unitPreference = unitPreference))
        }
        val updated = handleResponse<UserProfileDto>(response)
        val cached = DudaLocalStorage.getUserProfile()
        val merged = (cached ?: updated).copy(unitPreference = updated.unitPreference)
        DudaLocalStorage.setUserProfile(merged)
        return merged
    }

    suspend fun updateProfileMe(request: UpdateProfileMeRequestDto): UserProfileDto {
        val response = client.put("${baseUrl()}/profile/me") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        val updated = normalizeRemoteProfile(handleResponse<UserProfileDto>(response), DudaLocalStorage.getUserProfile())
        DudaLocalStorage.setUserProfile(updated)
        return updated
    }

    suspend fun logout() {
        try {
            client.post("${baseUrl()}/auth/logout") {
                header("Accept-Language", language())
                token()?.let { header("Authorization", "Bearer $it") }
            }
        } catch (_: Exception) {
        }
        DudaLocalStorage.clearAuthSession()
    }

    // ========================================================================
    // 2. EXERCISES (/exercises)
    // ========================================================================

    suspend fun getExercises(
        search: String? = null,
        muscleGroup: String? = null,
        equipment: String? = null
    ): List<Exercise> {
        val response = client.get("${baseUrl()}/exercises") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
            muscleGroup?.takeIf { it.isNotBlank() && it.lowercase() != "all" }?.let { parameter("muscle_group", it.lowercase()) }
            equipment?.takeIf { it.isNotBlank() && it.lowercase() != "all" }?.let { parameter("equipment", it.lowercase()) }
        }
        return handleResponse(response)
    }

    suspend fun createExercise(request: SaveExerciseRequestDto): Exercise {
        val response = client.post("${baseUrl()}/exercises") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun updateExercise(exerciseId: String, request: SaveExerciseRequestDto): Exercise {
        val response = client.put("${baseUrl()}/exercises/$exerciseId") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun deleteExercise(exerciseId: String) {
        val response = client.delete("${baseUrl()}/exercises/$exerciseId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    // ========================================================================
    // 3. ROUTINES (/routines)
    // ========================================================================

    suspend fun getRoutines(): List<Routine> {
        val response = client.get("${baseUrl()}/routines") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun createRoutine(request: SaveRoutineRequestDto): Routine {
        val response = client.post("${baseUrl()}/routines") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun updateRoutine(routineId: String, request: SaveRoutineRequestDto): Routine {
        val response = client.put("${baseUrl()}/routines/$routineId") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun deleteRoutine(routineId: String) {
        val response = client.delete("${baseUrl()}/routines/$routineId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun reorderRoutines(routineIds: List<String>): List<Routine> {
        val response = client.put("${baseUrl()}/routines/reorder") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(dev.neverpaid.health.domain.model.ReorderRoutinesRequestDto(routineIds = routineIds))
        }
        return handleResponse(response)
    }

    // ========================================================================
    // 4. WORKOUTS (/workouts, /workouts/previous, /workouts/{id}/finish)
    // ========================================================================

    suspend fun getWorkouts(limit: Int = 50, offset: Int = 0): List<Workout> {
        val response = client.get("${baseUrl()}/workouts") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            parameter("limit", limit)
            parameter("offset", offset)
        }
        val wrapper = handleResponse<WorkoutsListResponseDto>(response)
        return wrapper.items
    }

    suspend fun startWorkoutRemote(request: StartWorkoutRequestDto): Workout {
        val response = client.post("${baseUrl()}/workouts") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun getActiveWorkoutRemote(): Workout? {
        val response = client.get("${baseUrl()}/workouts/active") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        if (response.status == HttpStatusCode.NoContent) return null
        return handleResponse(response)
    }

    suspend fun updateActiveWorkoutRemote(workoutId: String, request: UpdateWorkoutRequestDto): Workout {
        val response = client.put("${baseUrl()}/workouts/$workoutId") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun getPreviousPerformance(
        exerciseIds: List<String>,
        exerciseNames: List<String>
    ): PreviousPerformanceResponseDto {
        val response = client.get("${baseUrl()}/workouts/previous") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            if (exerciseIds.isNotEmpty()) {
                parameter("exercise_ids", exerciseIds.joinToString(","))
            }
            if (exerciseNames.isNotEmpty()) {
                parameter("exercise_names", exerciseNames.joinToString("||"))
            }
        }
        return handleResponse(response)
    }

    suspend fun finishWorkoutRemote(workoutId: String, request: FinishWorkoutRequestDto): Workout {
        val response = client.post("${baseUrl()}/workouts/$workoutId/finish") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun cancelWorkoutRemote(workoutId: String) {
        val response = client.post("${baseUrl()}/workouts/$workoutId/cancel") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun deleteWorkout(workoutId: String) {
        val response = client.delete("${baseUrl()}/workouts/$workoutId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    // ========================================================================
    // 5. PROGRAMS, SPLITS & COMMUNITY (/programs, /athletes, /feedback, /platform/stats)
    // ========================================================================

    suspend fun getPrograms(
        tab: String = "library",
        splitType: String? = null,
        search: String? = null
    ): List<TrainingProgram> {
        val response = client.get("${baseUrl()}/programs") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            parameter("tab", tab)
            splitType?.takeIf { it.isNotBlank() && it != "all" }?.let { parameter("split_type", it) }
            search?.takeIf { it.isNotBlank() }?.let { parameter("search", it) }
        }
        return handleResponse(response)
    }

    suspend fun createProgram(request: SaveProgramRequestDto): TrainingProgram {
        val response = client.post("${baseUrl()}/programs") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun updateProgram(programId: String, request: SaveProgramRequestDto): TrainingProgram {
        val response = client.put("${baseUrl()}/programs/$programId") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun deleteProgram(programId: String) {
        val response = client.delete("${baseUrl()}/programs/$programId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun publishProgram(programId: String, isPublic: Boolean) {
        val response = client.post("${baseUrl()}/programs/$programId/publish") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(PublishProgramRequestDto(isPublic = isPublic))
        }
        handleResponse<Unit>(response)
    }

    suspend fun installProgram(programId: String, setActive: Boolean = true): UserProgram {
        val response = client.post("${baseUrl()}/programs/$programId/install") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(InstallProgramRequestDto(setActive = setActive))
        }
        return handleResponse(response)
    }

    suspend fun getActiveProgram(): ActiveProgramBundle? {
        val response = client.get("${baseUrl()}/programs/user/active") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        if (response.status == HttpStatusCode.NoContent) return null
        return handleResponse<ActiveProgramBundle>(response)
    }

    suspend fun setActiveUserProgram(userProgramId: String) {
        val response = client.post("${baseUrl()}/programs/user/active") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(SetActiveProgramRequestDto(userProgramId = userProgramId))
        }
        handleResponse<Unit>(response)
    }

    suspend fun advanceActiveProgramDay(): ActiveProgramBundle? {
        val primary = client.post("${baseUrl()}/programs/active/advance") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        val response = if (primary.status == HttpStatusCode.NotFound) {
            client.post("${baseUrl()}/programs/user/active/advance") {
                header("Accept-Language", language())
                token()?.let { header("Authorization", "Bearer $it") }
            }
        } else {
            primary
        }
        if (response.status == HttpStatusCode.NoContent) return null
        if (response.status.isSuccess()) {
            return runCatching { response.body<ActiveProgramBundle>() }.getOrNull()
        }
        return handleResponse(response)
    }

    suspend fun deactivateActiveProgram() {
        val primary = client.delete("${baseUrl()}/programs/active") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        val response = if (primary.status == HttpStatusCode.NotFound) {
            client.delete("${baseUrl()}/programs/user/active") {
                header("Accept-Language", language())
                token()?.let { header("Authorization", "Bearer $it") }
            }
        } else {
            primary
        }
        handleResponse<Unit>(response)
    }

    suspend fun getInstalledPrograms(): List<ActiveProgramBundle> {
        val response = client.get("${baseUrl()}/programs/user/installed") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getProgramLikeStatus(programId: String): LikeStatusResponseDto {
        val response = client.get("${baseUrl()}/programs/$programId/like") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun toggleLikeProgram(programId: String): LikeStatusResponseDto {
        val response = client.post("${baseUrl()}/programs/$programId/like") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getProgramComments(programId: String): List<ProgramComment> {
        val response = client.get("${baseUrl()}/programs/$programId/comments") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun postProgramComment(
        programId: String,
        content: String,
        parentId: String? = null,
        authorName: String? = null,
        avatarUrl: String? = null
    ): ProgramComment {
        val response = client.post("${baseUrl()}/programs/$programId/comments") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(
                PostProgramCommentRequestDto(
                    content = content,
                    parentId = parentId,
                    authorName = authorName,
                    avatarUrl = avatarUrl
                )
            )
        }
        return handleResponse(response)
    }

    suspend fun upvoteProgramComment(programId: String, commentId: String): CommentUpvoteResponseDto {
        val response = client.post("${baseUrl()}/programs/$programId/comments/$commentId/upvote") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun deleteProgramComment(programId: String, commentId: String) {
        val response = client.delete("${baseUrl()}/programs/$programId/comments/$commentId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun getAthleteProfile(athleteId: String): AthleteProfile {
        val response = client.get("${baseUrl()}/athletes/$athleteId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getPlatformStats(): PlatformStats {
        val response = client.get("${baseUrl()}/platform/stats") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getFeedbackList(): List<FeedbackReport> {
        val response = client.get("${baseUrl()}/feedback") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun submitFeedback(request: CreateFeedbackRequestDto): FeedbackReport {
        val response = client.post("${baseUrl()}/feedback") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun upvoteFeedback(feedbackId: String): CommentUpvoteResponseDto {
        val response = client.post("${baseUrl()}/feedback/$feedbackId/upvote") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    // ========================================================================
    // 6. TASKS, SCHEDULE & FOCUS SESSIONS (/todos)
    // ========================================================================

    suspend fun getDailySchedule(date: String): DailyScheduleResponseDto {
        val response = client.get("${baseUrl()}/todos") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            parameter("date", date)
        }
        return handleResponse<RemoteDailyScheduleDto>(response).toDomain()
    }

    suspend fun createTodo(request: SaveTodoRequestDto): TodoTask {
        val response = client.post("${baseUrl()}/todos") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request.toRemote())
        }
        return handleResponse<RemoteTodoDto>(response).toDomain(queryDate = request.scheduledDate)
    }

    suspend fun updateTodo(todoId: String, request: SaveTodoRequestDto): TodoTask {
        val response = client.put("${baseUrl()}/todos/$todoId") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request.toRemote())
        }
        return handleResponse<RemoteTodoDto>(response).toDomain(queryDate = request.scheduledDate)
    }

    suspend fun toggleTodo(todoId: String, date: String): TodoTask {
        val response = client.post("${baseUrl()}/todos/$todoId/toggle") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            parameter("date", date)
        }
        return handleResponse<RemoteTodoDto>(response).toDomain(queryDate = date)
    }

    suspend fun deleteTodo(todoId: String) {
        val response = client.delete("${baseUrl()}/todos/$todoId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun getActivityLogs(date: String): List<ActivityLogItem> {
        val response = client.get("${baseUrl()}/todos/activity-logs") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            parameter("date", date)
        }
        return handleResponse(response)
    }

    suspend fun deleteActivityLog(logId: String) {
        val response = client.delete("${baseUrl()}/todos/activity-logs/$logId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun logFocusSession(request: LogFocusSessionRequestDto): ActivityLogItem {
        val response = client.post("${baseUrl()}/todos/focus-sessions") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    // ========================================================================
    // 7. NUTRITION (/nutrition/today, /nutrition/analyze-photo, /nutrition/estimate-text, /nutrition/meals)
    // ========================================================================

    suspend fun getNutritionToday(date: String = ""): DailyNutritionSummaryDto {
        val response = client.get("${baseUrl()}/nutrition/today") {
            if (date.isNotBlank()) parameter("date", date)
            parameter("timezone", kotlinx.datetime.TimeZone.currentSystemDefault().id)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun analyzeFoodPhoto(
        imageBase64: String,
        mimeType: String = "image/jpeg",
        notes: String = ""
    ): MealAnalysisResult {
        val response = client.post("${baseUrl()}/nutrition/analyze-photo") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(
                AnalyzePhotoRequestDto(
                    imageBase64 = imageBase64,
                    mimeType = mimeType,
                    notes = notes,
                    language = language()
                )
            )
        }
        return handleResponse(response)
    }

    suspend fun estimateFoodText(description: String): MealAnalysisResult {
        val response = client.post("${baseUrl()}/nutrition/estimate-text") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(
                EstimateTextFoodRequestDto(
                    description = description,
                    language = language()
                )
            )
        }
        return handleResponse(response)
    }

    suspend fun saveMealLog(request: SaveMealRequestDto): MealLog {
        val response = client.post("${baseUrl()}/nutrition/meals") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun updateMealLog(mealId: String, request: SaveMealRequestDto): MealLog {
        val putResp = client.put("${baseUrl()}/nutrition/meals/$mealId") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        if (putResp.status == HttpStatusCode.NotFound || putResp.status == HttpStatusCode.MethodNotAllowed) {
            // Safe create-before-delete fallback: never deletes old meal if save fails
            val created = saveMealLog(request)
            runCatching { deleteMealLog(mealId) }
            return created
        }
        return handleResponse(putResp)
    }

    suspend fun deleteMealLog(mealId: String) {
        val response = client.delete("${baseUrl()}/nutrition/meals/$mealId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    suspend fun getWater(date: String): WaterLogDto {
        val response = client.get("${baseUrl()}/nutrition/water") {
            if (date.isNotBlank()) parameter("date", date)
            parameter("timezone", kotlinx.datetime.TimeZone.currentSystemDefault().id)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun saveWater(date: String, waterMl: Int, goalMl: Int): WaterLogDto {
        val response = client.put("${baseUrl()}/nutrition/water") {
            contentType(ContentType.Application.Json)
            parameter("timezone", kotlinx.datetime.TimeZone.currentSystemDefault().id)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(SaveWaterRequestDto(date = date, waterMl = waterMl, goalMl = goalMl))
        }
        return handleResponse(response)
    }

    // ========================================================================
    // 8. AI COACH (/coach/insights, /coach/messages, /coach/chat)
    // ========================================================================

    suspend fun getCoachInsights(): CoachInsight {
        val response = client.get("${baseUrl()}/coach/insights") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getCoachMessages(): List<ChatMessage> {
        val response = client.get("${baseUrl()}/coach/messages") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun sendCoachChat(
        message: String,
        imageBase64: String? = null,
        mimeType: String? = null,
        history: List<CoachChatHistoryItemDto> = emptyList()
    ): CoachChatResponseDto {
        val response = client.post("${baseUrl()}/coach/chat") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(
                CoachChatRequestDto(
                    message = message,
                    imageBase64 = imageBase64,
                    mimeType = mimeType,
                    history = history
                )
            )
        }
        return handleResponse(response)
    }

    suspend fun clearCoachMessages() {
        val response = client.delete("${baseUrl()}/coach/messages") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }

    // ========================================================================
    // 9. PROGRESS & RECORDS (/progress/records, /progress/history/{exerciseId})
    // ========================================================================

    suspend fun getProgressRecords(): List<ExerciseRecordGroupDto> {
        val response = client.get("${baseUrl()}/progress/records") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getExerciseHistory(exerciseId: String): ExerciseHistoryResponseDto {
        val response = client.get("${baseUrl()}/progress/history/$exerciseId") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    // ========================================================================
    // 10. BODY LOGS & TREND (/body/logs, /body/trend)
    // ========================================================================

    suspend fun getBodyTrend(): BodyTrendResponseDto {
        val response = client.get("${baseUrl()}/body/trend") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun getBodyLogs(): List<BodyMeasurement> {
        val response = client.get("${baseUrl()}/body/logs") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        return handleResponse(response)
    }

    suspend fun saveBodyLog(request: SaveBodyLogRequestDto): BodyMeasurement {
        val response = client.post("${baseUrl()}/body/logs") {
            contentType(ContentType.Application.Json)
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
            setBody(request)
        }
        return handleResponse(response)
    }

    suspend fun deleteBodyLog(date: String) {
        val response = client.delete("${baseUrl()}/body/logs/$date") {
            header("Accept-Language", language())
            token()?.let { header("Authorization", "Bearer $it") }
        }
        handleResponse<Unit>(response)
    }
}
