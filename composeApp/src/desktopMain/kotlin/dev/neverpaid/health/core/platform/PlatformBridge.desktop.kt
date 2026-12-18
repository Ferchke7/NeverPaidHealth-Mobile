package dev.neverpaid.health.core.platform

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import dev.neverpaid.health.core.storage.DudaLocalStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.skia.Image as SkiaImage
import java.awt.Desktop
import java.awt.Toolkit
import java.io.File
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.Properties
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import javax.swing.JFileChooser
import javax.swing.SwingUtilities
import javax.swing.filechooser.FileNameExtensionFilter

private object DesktopRuntime {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val prefsLock = Any()
    val prefsDir: File by lazy {
        val xdg = System.getenv("XDG_DATA_HOME")?.takeIf { it.isNotBlank() }
        val base = if (xdg != null) File(xdg) else File(System.getProperty("user.home"), ".local/share")
        File(base, "duda-uz").apply { mkdirs() }
    }
    val prefsFile: File by lazy { File(prefsDir, "prefs.properties") }
    val props: Properties by lazy {
        Properties().apply {
            if (prefsFile.exists()) {
                runCatching { prefsFile.inputStream().use { load(it) } }
            }
        }
    }

    val scheduledTimers = ConcurrentHashMap<String, Job>()
    var focusAlarmJob: Job? = null
    @Volatile var focusAlarmRinging: Boolean = false
    @Volatile var focusAlarmListener: ((Boolean) -> Unit)? = null
    @Volatile var liveWorkoutState: LiveWorkoutWidgetState? = null
    val widgetStateFile: File by lazy { File(prefsDir, "widget-state.json") }

    private fun jsonEscape(s: String): String = buildString(s.length + 2) {
        append('"')
        for (c in s) {
            when (c) {
                '"' -> append("\\\"")
                '\\' -> append("\\\\")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(c)
            }
        }
        append('"')
    }

    fun exportWidgetState() {
        runCatching {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val todos = DudaLocalStorage.getTodos(today).orEmpty()
            val done = todos.count { it.status == "completed" }
            val total = todos.size
            val pending = todos.filter { it.status != "completed" && it.status != "skipped" }
                .take(8)
                .map { it.title }
            val wk = liveWorkoutState

            val pendingJson = pending.joinToString(",") { jsonEscape(it) }
            val workoutJson = if (wk != null) {
                """{"title":${jsonEscape(wk.workoutTitle)},"sets":"${wk.completedSets}/${wk.totalSets}","exercise":${jsonEscape(wk.currentExerciseName)},"restEndEpochMs":${wk.restEndEpochMs}}"""
            } else {
                "null"
            }

            val payload = """{"date":${jsonEscape(today)},"done":$done,"total":$total,"pending":[$pendingJson],"workout":$workoutJson,"updatedAt":${System.currentTimeMillis()}}"""
            val tmp = File(prefsDir, "widget-state.json.tmp")
            tmp.writeText(payload, Charsets.UTF_8)
            tmp.renameTo(widgetStateFile)
        }
    }

    fun saveProps() {
        runCatching {
            prefsFile.outputStream().use { props.store(it, "duda.uz Linux Desktop preferences") }
        }
    }

    fun sendLinuxNotification(title: String, body: String) {
        scope.launch {
            runCatching {
                ProcessBuilder("notify-send", "-a", "duda.uz", title, body)
                    .redirectErrorStream(true)
                    .start()
            }
        }
    }
}

actual object PlatformBridge {
    actual fun vibrate() {
        // No haptic motor on Linux Desktop
    }

    actual fun vibrateAlarmAlert(durationSeconds: Int) {
        // No haptic motor on Linux Desktop
    }

    actual fun stopAlertVibration() = Unit

    actual fun showToast(message: String) {
        println("[duda.uz Linux]: $message")
        DesktopRuntime.sendLinuxNotification("duda.uz", message)
    }

    actual fun currentTimeMillis(): Long = System.currentTimeMillis()

    actual fun generateUuid(): String = UUID.randomUUID().toString()

    actual fun formatDate(epochMs: Long, pattern: String): String {
        return try {
            SimpleDateFormat(pattern, Locale.getDefault()).format(Date(epochMs))
        } catch (_: Exception) {
            SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(epochMs))
        }
    }

    actual fun putString(key: String, value: String) {
        synchronized(DesktopRuntime.prefsLock) {
            DesktopRuntime.props.setProperty(key, value)
            DesktopRuntime.saveProps()
        }
        if (key.startsWith("np_todos_v2_")) {
            DesktopRuntime.exportWidgetState()
        }
    }

    actual fun getString(key: String): String? {
        synchronized(DesktopRuntime.prefsLock) {
            return DesktopRuntime.props.getProperty(key)
        }
    }

    actual fun remove(key: String) {
        synchronized(DesktopRuntime.prefsLock) {
            DesktopRuntime.props.remove(key)
            DesktopRuntime.saveProps()
        }
    }

    actual fun clear() {
        synchronized(DesktopRuntime.prefsLock) {
            DesktopRuntime.props.clear()
            DesktopRuntime.saveProps()
        }
    }

    actual fun decodeBase64ToString(base64: String): String? {
        return try {
            String(Base64.getUrlDecoder().decode(base64), Charsets.UTF_8)
        } catch (_: Exception) {
            try {
                String(Base64.getDecoder().decode(base64), Charsets.UTF_8)
            } catch (_: Exception) {
                null
            }
        }
    }

    actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? {
        if (bytes.isEmpty()) return null
        return try {
            SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    actual fun openUrl(url: String) {
        DesktopRuntime.scope.launch {
            val openedWithDesktop = runCatching {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(URI(url))
                    true
                } else {
                    false
                }
            }.getOrDefault(false)

            if (!openedWithDesktop) {
                runCatching {
                    ProcessBuilder("xdg-open", url).start()
                }
            }
        }
    }

    actual fun scheduleTimerNotification(
        timerId: String,
        triggerAtEpochMs: Long,
        title: String,
        body: String,
        showOngoingCountdown: Boolean,
        ongoingTitle: String,
        ongoingBody: String
    ) {
        cancelTimerNotification(timerId)
        val delayMs = (triggerAtEpochMs - currentTimeMillis()).coerceAtLeast(250L)
        DesktopRuntime.scheduledTimers[timerId] = DesktopRuntime.scope.launch {
            delay(delayMs)
            showTimerAlertNotification(timerId, title, body)
        }
    }

    actual fun cancelTimerNotification(timerId: String) {
        DesktopRuntime.scheduledTimers.remove(timerId)?.cancel()
    }

    actual fun showTimerAlertNotification(timerId: String, title: String, body: String) {
        DesktopRuntime.sendLinuxNotification(title, body)
        playAlertSound()
    }

    actual fun playAlertSound() {
        if (!DudaLocalStorage.getUserPreferences().soundAlertsEnabled) return
        runCatching { Toolkit.getDefaultToolkit().beep() }
    }

    actual fun playFocusAlarm(preset: String, durationSeconds: Int) {
        stopFocusAlarm()
        val safeSec = durationSeconds.coerceIn(1, 15)
        DesktopRuntime.focusAlarmRinging = true
        DesktopRuntime.focusAlarmListener?.invoke(true)
        DesktopRuntime.focusAlarmJob = DesktopRuntime.scope.launch {
            try {
                repeat(safeSec) {
                    runCatching { Toolkit.getDefaultToolkit().beep() }
                    delay(1000L)
                }
            } finally {
                DesktopRuntime.focusAlarmRinging = false
                DesktopRuntime.focusAlarmListener?.invoke(false)
            }
        }
    }

    actual fun stopFocusAlarm() {
        DesktopRuntime.focusAlarmJob?.cancel()
        DesktopRuntime.focusAlarmJob = null
        if (DesktopRuntime.focusAlarmRinging) {
            DesktopRuntime.focusAlarmRinging = false
            DesktopRuntime.focusAlarmListener?.invoke(false)
        }
    }

    actual fun isFocusAlarmRinging(): Boolean = DesktopRuntime.focusAlarmRinging

    actual fun setFocusAlarmRingingListener(listener: ((Boolean) -> Unit)?) {
        DesktopRuntime.focusAlarmListener = listener
        listener?.invoke(DesktopRuntime.focusAlarmRinging)
    }

    actual fun requestNotificationPermission() = Unit

    actual fun isAppInForeground(): Boolean = true

    actual fun updateLiveWorkoutWidget(state: LiveWorkoutWidgetState?) {
        DesktopRuntime.liveWorkoutState = state
        DesktopRuntime.exportWidgetState()
    }

    actual fun setRestTimerExternalListener(listener: (() -> Unit)?) = Unit

    actual fun consumeOpenActiveWorkoutPending(): Boolean = false
}

@Composable
actual fun rememberNativeGoogleAuthLauncher(
    onSuccess: (idToken: String) -> Unit,
    onError: (errorMessage: String) -> Unit
): NativeGoogleAuthHandler {
    return remember {
        object : NativeGoogleAuthHandler {
            override fun signIn() {
                PlatformBridge.openUrl("https://duda.uz/login?desktop=1")
            }
        }
    }
}

@Composable
actual fun rememberImagePickerLauncher(
    onImageSelected: (base64: String, mimeType: String) -> Unit
): () -> Unit {
    return remember(onImageSelected) {
        {
            SwingUtilities.invokeLater {
                val chooser = JFileChooser().apply {
                    dialogTitle = "duda.uz — Выберите фото блюда"
                    fileFilter = FileNameExtensionFilter("Изображения (PNG, JPG, WEBP)", "png", "jpg", "jpeg", "webp")
                }
                if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                    val file = chooser.selectedFile
                    if (file != null && file.exists()) {
                        DesktopRuntime.scope.launch {
                            runCatching {
                                val bytes = file.readBytes()
                                val b64 = Base64.getEncoder().encodeToString(bytes)
                                val mime = when (file.extension.lowercase()) {
                                    "png" -> "image/png"
                                    "webp" -> "image/webp"
                                    else -> "image/jpeg"
                                }
                                onImageSelected(b64, mime)
                            }
                        }
                    }
                }
            }
        }
    }
}
