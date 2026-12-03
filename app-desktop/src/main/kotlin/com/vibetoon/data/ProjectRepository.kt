package com.vibetoon.data

import android.content.Context
import android.util.Log
import com.vibetoon.domain.project.NewProjectSpec
import com.vibetoon.domain.project.ProjectData
import com.vibetoon.domain.project.ProjectJson
import com.vibetoon.domain.project.ProjectMeta
import com.vibetoon.bridge.FileSystemBridge
import java.io.File
import java.util.UUID

private const val TAG = "VT/Project-Desktop"

/**
 * Desktop ProjectRepository — порт Android ProjectRepository.kt (использует WindowsContext.filesDir)
 * Логика 1:1, только Context -> WindowsContext (FileSystemBridge.projectsDir как fallback)
 */
class ProjectRepository(private val context: Context) {
    private val root: File = try { File(context.filesDir, "projects").apply { mkdirs() } } catch (_: Exception) { FileSystemBridge.projectsDir }

    private fun dir(id: String) = File(root, id)
    private fun jsonFile(id: String) = File(dir(id), "project.json")
    fun assetFile(id: String): File = File(dir(id), "assets/source.psd").also { it.parentFile?.mkdirs() }
    fun thumbnailFile(id: String): File = File(dir(id), "thumbnail.png")
    fun mediaFile(id: String, name: String): File = File(dir(id), "assets/$name").also { it.parentFile?.mkdirs() }
    fun fileOf(id: String, relative: String): File = File(dir(id), relative)
    fun mediaDir(id: String): File = File(dir(id), "assets").also { it.mkdirs() }

    fun list(): List<ProjectMeta> =
        (root.listFiles { f -> f.isDirectory }.orEmpty()).mapNotNull { d ->
            val f = File(d, "project.json")
            if (!f.exists()) return@mapNotNull null
            val stamp = f.lastModified() to f.length()
            metaCache[d.name]?.takeIf { it.first == stamp }?.let { return@mapNotNull it.second }
            ProjectJson.decodeMeta(f.readText()).onFailure { Log.w(TAG, "skip ${d.name}: ${it.message}") }
                .getOrNull()?.also { metaCache[d.name] = stamp to it }
        }.sortedByDescending { it.updatedAt }

    private val metaCache = java.util.concurrent.ConcurrentHashMap<String, Pair<Pair<Long, Long>, ProjectMeta>>()

    fun load(id: String): Result<ProjectData> = runCatching {
        val f = jsonFile(id)
        if (!f.exists()) error("Проект не найден")
        ProjectJson.decode(f.readText()).getOrThrow()
    }

    fun create(spec: NewProjectSpec): ProjectMeta {
        val now = System.currentTimeMillis()
        val meta = ProjectMeta(
            id = UUID.randomUUID().toString().take(8),
            name = spec.name.ifBlank { "Новый проект" },
            width = spec.width,
            height = spec.height,
            fps = com.vibetoon.domain.anim.FrameRates.clamp(spec.fps),
            background = spec.background,
            createdAt = now,
            updatedAt = now
        )
        save(ProjectData(meta))
        return meta
    }

    fun save(data: ProjectData) {
        val id = data.meta.id
        dir(id).mkdirs()
        val tmp = File(dir(id), "project.json.tmp")
        val target = jsonFile(id)
        tmp.writeText(ProjectJson.encode(data).getOrThrow())
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
        metaCache[id] = (target.lastModified() to target.length()) to data.meta
    }

    // Minimal appContext for defaultName fallback
    private val appContext: Context get() = context
}
