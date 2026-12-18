package dev.neverpaid.health

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.neverpaid.health.core.di.initKoin
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.navigation.DudaMobileApp

fun main(args: Array<String>) = application {
    initKoin()
    PlatformBridge.updateLiveWorkoutWidget(null)

    val startInWidgetMode = args.any { it == "--widget" || it == "-w" }
    var showFullApp by remember { mutableStateOf(!startInWidgetMode) }
    var showWidget by remember { mutableStateOf(startInWidgetMode) }

    if (showFullApp) {
        val windowState = rememberWindowState(
            size = DpSize(1360.dp, 860.dp),
            position = WindowPosition(Alignment.Center)
        )
        Window(
            onCloseRequest = {
                showFullApp = false
                if (!showWidget) exitApplication()
            },
            state = windowState,
            title = "duda.uz"
        ) {
            DudaMobileApp()
        }
    }

    if (showWidget) {
        val widgetState = rememberWindowState(
            size = DpSize(340.dp, 440.dp),
            position = WindowPosition(Alignment.TopEnd)
        )
        Window(
            onCloseRequest = {
                showWidget = false
                if (!showFullApp) exitApplication()
            },
            state = widgetState,
            title = "duda.uz — Widget",
            alwaysOnTop = true
        ) {
            DesktopWidgetContent(
                onOpenFullApp = { showFullApp = true }
            )
        }
    }
}
