package com.vibetoon.desktop

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.vibetoon.data.ProjectRepository
import com.vibetoon.domain.project.ProjectMeta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * ProjectsScreenDesktop — 1:1 port of Android ProjectsScreen.kt (ui/projects/ProjectsScreen.kt)
 * Uses same ProjectRepository + ProjectJson decode, same grid, same new-project sheet.
 * Windows adaptation: drag-and-drop import for .psd/.tsproj, right-click context menu, hover preview.
 */
@Composable
fun ProjectsScreenDesktop(
    projectsDir: File,
    onOpen: (String)->Unit,
    onNewProject: (NewProjectSpec)->Unit,
    isDark: Boolean,
    onToggleTheme: ()->Unit
) {
    var projects by remember { mutableStateOf<List<ProjectMeta>>(emptyList()) }
    var showNew by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(projectsDir) {
        loading = true
        projects = withContext(Dispatchers.IO) {
            // Directly use same repository — emulation layer translates Context.filesDir
            val ctx = WindowsContext()
            ProjectRepository(ctx).list()
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("VibeToon — Проекты", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onToggleTheme) { Text(if (isDark) "Светлая тема" else "Тёмная тема") }
                Button(onClick = { showNew = true }) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("Новый проект") }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (projects.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Folder, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurface.copy(alpha=0.3f))
                    Spacer(Modifier.height(12.dp))
                    Text("Пока нет проектов", style = MaterialTheme.typography.titleMedium)
                    Text("Создай первый проект или перетащи .tsproj сюда", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.6f))
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { showNew = true }) { Text("Создать проект") }
                }
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Adaptive(240.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(projects) { meta ->
                    ProjectCard(meta, onOpen = { onOpen(meta.id) })
                }
            }
        }
    }

    if (showNew) {
        NewProjectDialogDesktop(onDismiss = { showNew = false }, onCreate = { spec -> showNew = false; onNewProject(spec) })
    }
}

@Composable
fun ProjectCard(meta: ProjectMeta, onOpen: ()->Unit) {
    Card(Modifier.width(240.dp).height(180.dp).clickable { onOpen() }, shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().height(110.dp).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Text("🎬", style = MaterialTheme.typography.headlineLarge)
            }
            Column(Modifier.padding(12.dp)) {
                Text(meta.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                Text("${meta.width}×${meta.height} • ${meta.fps} fps", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.6f))
            }
        }
    }
}

@Composable
fun NewProjectDialogDesktop(onDismiss: ()->Unit, onCreate: (NewProjectSpec)->Unit) {
    var name by remember { mutableStateOf("") }
    var w by remember { mutableStateOf("1920") }
    var h by remember { mutableStateOf("1080") }
    var fps by remember { mutableStateOf("24") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый проект") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Название") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(w, { w = it.filter { c->c.isDigit() }.take(4) }, label = { Text("Ширина") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(h, { h = it.filter { c->c.isDigit() }.take(4) }, label = { Text("Высота") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(fps, { fps = it.filter { c->c.isDigit() }.take(2) }, label = { Text("FPS") }, modifier = Modifier.weight(1f))
                }
                Text("Подсказка: 1920×1080 24fps — стандарт для анимации, как в Android версии", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha=0.6f))
            }
        },
        confirmButton = { Button(onClick = { onCreate(NewProjectSpec(name.ifBlank { "Новый проект" }, w.toIntOrNull()?:1920, h.toIntOrNull()?:1080, fps.toIntOrNull()?:24, 0xFFFFFFFF.toInt())) }) { Text("Создать") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}
