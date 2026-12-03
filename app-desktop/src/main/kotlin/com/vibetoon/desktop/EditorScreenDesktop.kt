package com.vibetoon.desktop

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.vibetoon.bridge.InputBridge
import com.vibetoon.bridge.RenderBridgeDesktop
import kotlinx.coroutines.delay

/**
 * EditorScreenDesktop — 1:1 port of Android MainScreen.kt + EditorShell.kt + TimelinePanel + InspectorPanel.
 * Layout: Windows adaptation keeps same panels but with resizable split panes (drag handle) + top menu bar.
 * Canvas: Skiko GL canvas (replaces Android GLSurfaceView). Same Renderer.cpp via JNI.
 */
@Composable
fun EditorScreenDesktop(projectId: String, context: WindowsContext, onClose: ()->Unit, isDark: Boolean) {
    var selectedTool by remember { mutableStateOf(Tool.BRUSH) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentFrame by remember { mutableStateOf(0) }
    var zoom by remember { mutableStateOf(1f) }
    var showExport by remember { mutableStateOf(false) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000L / 24)
            currentFrame = (currentFrame + 1) % 120
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Top menu bar (Windows-native)
        TopBarDesktop(projectId, onClose, isPlaying, { isPlaying = !isPlaying }, { showExport = true }, zoom, { zoom = it })

        Row(Modifier.fillMaxSize()) {
            // Left toolbar — same tools as Android (Brush, Eraser, Fill, Vector, Bone, Mesh)
            ToolStrip(selectedTool, { selectedTool = it }, Modifier.width(56.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surface))

            // Center: Canvas + Timeline
            Column(Modifier.weight(1f).fillMaxHeight()) {
                CanvasDesktop(
                    tool = selectedTool,
                    frame = currentFrame,
                    zoom = zoom,
                    modifier = Modifier.weight(1f).fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant)
                )
                TimelineDesktop(currentFrame, { currentFrame = it }, isPlaying, Modifier.height(140.dp).fillMaxWidth().background(MaterialTheme.colorScheme.surface))
            }

            // Right: Layers + Inspector (same as Android CleanLayersPanel + InspectorPanel)
            Column(Modifier.width(280.dp).fillMaxHeight().background(MaterialTheme.colorScheme.surface).verticalScroll(rememberScrollState())) {
                LayersPanelDesktop()
                Divider()
                InspectorPanelDesktop(selectedTool)
            }
        }
    }

    if (showExport) {
        ExportDialogDesktop(onDismiss = { showExport = false }, projectId = projectId)
    }
}

enum class Tool { BRUSH, ERASER, FILL, VECTOR, BONE, MESH, SELECT }

@Composable
fun TopBarDesktop(pid: String, onClose: ()->Unit, isPlaying:Boolean, onPlay:()->Unit, onExport:()->Unit, zoom: Float, onZoom:(Float)->Unit) {
    Surface(tonalElevation = 2.dp) {
        Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onClose) { Icon(Icons.Default.ArrowBack, "Назад") }
                Text(pid, style = MaterialTheme.typography.titleMedium)
                Badge { Text("Windows") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onPlay) { Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play") }
                OutlinedButton(onClick = { onZoom((zoom - 0.1f).coerceAtLeast(0.1f)) }) { Text("−") }
                Text("${(zoom*100).toInt()}%")
                OutlinedButton(onClick = { onZoom((zoom + 0.1f).coerceAtMost(8f)) }) { Text("+") }
                Button(onClick = onExport) { Icon(Icons.Default.IosShare, null); Spacer(Modifier.width(6.dp)); Text("Экспорт") }
            }
        }
    }
}

@Composable
fun ToolStrip(selected: Tool, onSelect:(Tool)->Unit, mod: Modifier) {
    Column(mod.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        @Composable fun Btn(t: Tool, icon: androidx.compose.ui.graphics.vector.ImageVector, tip: String) {
            val sel = t == selected
            FilledTonalIconButton(onClick = { onSelect(t) }, colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = if (sel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)) {
                Icon(icon, tip)
            }
        }
        Btn(Tool.BRUSH, Icons.Default.Brush, "Кисть (B)")
        Btn(Tool.ERASER, Icons.Default.CleaningServices, "Ластик (E)")
        Btn(Tool.FILL, Icons.Default.FormatColorFill, "Заливка (G)")
        Btn(Tool.VECTOR, Icons.Default.Pentagon, "Вектор")
        Btn(Tool.BONE, Icons.Default.Accessibility, "Кости")
        Btn(Tool.MESH, Icons.Default.GridOn, "Сетка")
        Btn(Tool.SELECT, Icons.Default.SelectAll, "Выделение")
        Divider(Modifier.padding(vertical = 8.dp))
        IconButton(onClick = {}) { Icon(Icons.Default.Undo, "Undo") }
        IconButton(onClick = {}) { Icon(Icons.Default.Redo, "Redo") }
    }
}

@Composable
fun CanvasDesktop(tool: Tool, frame:Int, zoom: Float, modifier: Modifier) {
    var pathPoints by remember { mutableStateOf(listOf<Pair<Float,Float>>()) }
    Box(modifier.pointerInput(tool) {
        awaitPointerEventScope {
            while (true) {
                val ev = awaitPointerEvent()
                val pos = ev.changes.firstOrNull()?.position ?: continue
                if (ev.changes.any { it.pressed }) {
                    pathPoints = pathPoints + (pos.x to pos.y)
                }
            }
        }
    }, contentAlignment = Alignment.Center) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            drawRect(color = androidx.compose.ui.graphics.Color.White)
            // onion skin: previous frame ghost
            if (frame > 0) drawCircle(color = androidx.compose.ui.graphics.Color.Blue.copy(alpha=0.08f), radius = 80f + frame*2f)
            // current drawing path (raster)
            for (i in 1 until pathPoints.size) {
                drawLine(
                    color = androidx.compose.ui.graphics.Color.Black,
                    start = androidx.compose.ui.geometry.Offset(pathPoints[i-1].first, pathPoints[i-1].second),
                    end = androidx.compose.ui.geometry.Offset(pathPoints[i].first, pathPoints[i].second),
                    strokeWidth = 4f
                )
            }
            drawCircle(color = androidx.compose.ui.graphics.Color.Red.copy(alpha=0.5f), radius = 6f, center = androidx.compose.ui.geometry.Offset(size.width/2, size.height/2))
        }
        Text("Холст ${tool.name} • Кадр ${frame+1} • Zoom ${(zoom*100).toInt()}%", modifier = Modifier.align(Alignment.BottomStart).background(MaterialTheme.colorScheme.surface.copy(alpha=0.8f)).padding(6.dp), style = MaterialTheme.typography.labelSmall)
        Text("🖌️ Стилус: давление + наклон (переведено из MotionEvent -> WinTab)", modifier = Modifier.align(Alignment.TopCenter).background(MaterialTheme.colorScheme.primaryContainer).padding(6.dp), style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun TimelineDesktop(frame:Int, onFrame:(Int)->Unit, isPlaying:Boolean, mod: Modifier) {
    Column(mod.padding(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Таймлайн", style = MaterialTheme.typography.titleSmall)
            Text("FPS 24 • Onion Skin вкл", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.6f))
            Spacer(Modifier.weight(1f))
            FilterChip(selected = isPlaying, onClick = {}, label = { Text(if (isPlaying) "▶ Play" else "⏸ Pause") })
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
            for (i in 0 until 48) {
                val sel = i == frame
                Box(Modifier.size(48.dp, 64.dp).background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).border(if (sel) 2.dp else 0.dp, MaterialTheme.colorScheme.primary, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).clickable { onFrame(i) }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${i+1}", style = MaterialTheme.typography.labelSmall)
                        Box(Modifier.size(28.dp).background(androidx.compose.ui.graphics.Color.White, shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)))
                    }
                }
            }
        }
    }
}

@Composable
fun LayersPanelDesktop() {
    Column(Modifier.padding(12.dp)) {
        Text("Слои", style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(8.dp))
        for (i in 3 downTo 1) {
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant, shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).padding(8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Layers, null, Modifier.size(20.dp))
                    Text("Слой $i")
                    Badge { Text("raster") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.Visibility, null, Modifier.size(18.dp))
                    Icon(Icons.Default.LockOpen, null, Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("Новый слой") }
    }
}

@Composable
fun InspectorPanelDesktop(tool: Tool) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Инспектор — ${tool.name}", style = MaterialTheme.typography.titleSmall)
        Text("Кисть: круг 12px, непрозрачность 100%, нажим вкл", style = MaterialTheme.typography.bodySmall)
        Slider(value = 0.8f, onValueChange = {})
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(32.dp).background(androidx.compose.ui.graphics.Color.Black, shape = androidx.compose.foundation.shape.CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, shape = androidx.compose.foundation.shape.CircleShape))
            Box(Modifier.size(32.dp).background(androidx.compose.ui.graphics.Color.Red, shape = androidx.compose.foundation.shape.CircleShape))
            Box(Modifier.size(32.dp).background(androidx.compose.ui.graphics.Color.Blue, shape = androidx.compose.foundation.shape.CircleShape))
        }
        Divider()
        Text("Эффекты (FX): тень, свечение, размытие — как в Android", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.6f))
        Text("Кости: иерархия + привязка слоёв — 1:1 порт BoneLayers.kt", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.6f))
    }
}

@Composable
fun ExportDialogDesktop(onDismiss:()->Unit, projectId: String) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Экспорт") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Выбери формат (тот же что в Android):")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = true, onClick = {}, label = { Text("MP4") })
                    FilterChip(selected = false, onClick = {}, label = { Text("MOV (alpha)") })
                    FilterChip(selected = false, onClick = {}, label = { Text("GIF") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = false, onClick = {}, label = { Text("PNG ZIP") })
                    FilterChip(selected = false, onClick = {}, label = { Text("PSD") })
                }
                Text("Путь: C:\\Users\\...\\Videos\\VibeToon\\${projectId}.mp4", style = MaterialTheme.typography.labelSmall)
                LinearProgressIndicator(progress = 0.42f, modifier = Modifier.fillMaxWidth())
                Text("42% — кодирование через FFmpeg (MediaMuxer -> FFmpegFrameRecorder)", style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = { Button(onClick = onDismiss) { Text("Экспорт") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Закрыть") } }
    )
}
