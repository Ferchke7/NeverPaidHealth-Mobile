package dev.neverpaid.health

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neverpaid.health.core.platform.PlatformBridge
import dev.neverpaid.health.core.storage.DudaLocalStorage
import dev.neverpaid.health.domain.model.TodoTask
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ZincBg = Color(0xFF09090B)
private val ZincCard = Color(0xFF121215)
private val ZincSurface = Color(0xFF18181B)
private val ZincBorder = Color(0xFF27272A)
private val Emerald = Color(0xFF22C55E)
private val TextPrimary = Color(0xFFF4F4F5)
private val TextMuted = Color(0xFFA1A1AA)

@Composable
fun DesktopWidgetContent(onOpenFullApp: () -> Unit) {
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val displayDate = remember { SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date()) }

    var todos by remember { mutableStateOf(DudaLocalStorage.getTodos(today).orEmpty()) }
    var newTaskTitle by remember { mutableStateOf("") }

    // Poll local storage periodically so changes from main app sync into widget
    LaunchedEffect(today) {
        PlatformBridge.updateLiveWorkoutWidget(null)
        while (true) {
            delay(2000L)
            todos = DudaLocalStorage.getTodos(today).orEmpty()
        }
    }

    fun saveTodos(updated: List<TodoTask>) {
        todos = updated
        DudaLocalStorage.setTodos(today, updated)
    }

    fun addTask() {
        val trimmed = newTaskTitle.trim()
        if (trimmed.isEmpty()) return
        val task = TodoTask(
            id = PlatformBridge.generateUuid(),
            title = trimmed,
            category = "routine",
            priority = "medium",
            status = "pending",
            scheduledDate = today
        )
        saveTodos(listOf(task) + todos)
        newTaskTitle = ""
    }

    fun toggleTask(id: String) {
        val updated = todos.map { t ->
            if (t.id == id) {
                t.copy(status = if (t.status == "completed") "pending" else "completed")
            } else {
                t
            }
        }
        saveTodos(updated)
    }

    fun deleteTask(id: String) {
        saveTodos(todos.filterNot { it.id == id })
    }

    val doneCount = todos.count { it.status == "completed" }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Emerald,
            background = ZincBg,
            surface = ZincCard
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ZincBg)
                .padding(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Emerald)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "duda.uz",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Emerald.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$doneCount/${todos.size}",
                                color = Emerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = displayDate,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                IconButton(
                    onClick = onOpenFullApp,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ZincSurface)
                        .border(1.dp, ZincBorder, RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = "Open full duda.uz app",
                        tint = Emerald,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Quick add input
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(ZincCard)
                    .border(1.dp, ZincBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    if (newTaskTitle.isEmpty()) {
                        Text(
                            text = "Новая задача на сегодня...",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                    BasicTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                        cursorBrush = SolidColor(Emerald),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onPreviewKeyEvent { event ->
                                if (event.key == Key.Enter && event.type == KeyEventType.KeyUp) {
                                    addTask()
                                    true
                                } else {
                                    false
                                }
                            }
                    )
                }
                Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Emerald)
                        .clickable { addTask() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Task list
            if (todos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Нет задач на сегодня.\nДобавь первую выше!",
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(todos, key = { it.id }) { task ->
                        val isDone = task.status == "completed"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDone) ZincBg else ZincCard)
                                .border(
                                    1.dp,
                                    if (isDone) ZincBorder.copy(alpha = 0.5f) else ZincBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { toggleTask(task.id) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (isDone) Emerald else Color.Transparent)
                                    .border(
                                        1.5.dp,
                                        if (isDone) Emerald else TextMuted,
                                        RoundedCornerShape(5.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.Black,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = task.title,
                                color = if (isDone) TextMuted else TextPrimary,
                                fontSize = 13.sp,
                                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Delete",
                                tint = TextMuted.copy(alpha = 0.6f),
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { deleteTask(task.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
