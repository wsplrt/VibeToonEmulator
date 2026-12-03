package com.vibetoon.desktop

import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.vibetoon.bridge.FileSystemBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.awt.Dimension
import java.io.File

/**
 * VibeToon Desktop - Windows entry point.
 * Mirrors Android MainActivity (MainActivity.kt: onCreate/setContent) for Windows.
 *
 * Emulation: Android WindowInsetsCompat/Type.systemBars() -> AWT Window insets
 *            Choreographer.postFrameCallback -> Swing Timer 16ms
 *            onTrimMemory -> System.gc + texture eviction
 */
fun main() = application {
    val context = remember { WindowsContext() }
    val projectsDir = remember { FileSystemBridge.projectsDir }

    var showProjects by remember { mutableStateOf(true) }
    var selectedProject by remember { mutableStateOf<String?>(null) }
    var isDark by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val windowState = rememberWindowState(width = 1280.dp, height = 800.dp)

    // Crash reporter (same as Android CrashReporter.kt, but writes to %APPDATA%/VibeToon/crash.log)
    DesktopCrashReporter.install(context)

    Window(
        onCloseRequest = ::exitApplication,
        title = "VibeToon 0.5.0 — Windows (emulated from Android)",
        state = windowState
    ) {
        window.minimumSize = Dimension(1024, 600)
        // Hide system bars equivalent: undecorated handled by Compose Window; we keep native decorations for Windows UX

        DesktopTheme(isDark) {
            if (showProjects) {
                ProjectsScreenDesktop(
                    projectsDir = projectsDir,
                    onOpen = { id -> selectedProject = id; showProjects = false },
                    onNewProject = { spec ->
                        scope.launch {
                            val id = DesktopProjectOps.create(context, spec)
                            selectedProject = id
                            showProjects = false
                        }
                    },
                    isDark = isDark,
                    onToggleTheme = { isDark = !isDark }
                )
            } else {
                val pid = selectedProject ?: return@DesktopTheme
                EditorScreenDesktop(
                    projectId = pid,
                    context = context,
                    onClose = { showProjects = true },
                    isDark = isDark
                )
            }
        }
    }
}

object DesktopCrashReporter {
    fun install(ctx: WindowsContext) {
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            runCatching {
                File(ctx.filesDir, "crash.log").appendText("\n--- \n" + e.stackTraceToString())
            }
        }
    }
}

object DesktopProjectOps {
    suspend fun create(ctx: WindowsContext, spec: NewProjectSpec): String = withContext(Dispatchers.IO) {
        // Reuses domain ProjectRepository logic 1:1 (ProjectRepository.kt now uses WindowsContext)
        val repo = com.vibetoon.data.ProjectRepository(ctx)
        repo.create(com.vibetoon.domain.project.NewProjectSpec(spec.name, spec.width, spec.height, spec.fps, spec.background.toLong() and 0xFFFFFFFFL)).id
    }
}
data class NewProjectSpec(val name: String, val width: Int, val height: Int, val fps: Int, val background: Int)
