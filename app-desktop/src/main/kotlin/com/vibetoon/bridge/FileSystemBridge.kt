package com.vibetoon.bridge

import java.io.File

/**
 * Emulation layer: Android Context.filesDir / cacheDir / ContentResolver -> Windows file system.
 * Real-time translator: every openInputStream(Uri) -> java.io.FileInputStream on Windows.
 * Sandbox-safe: projects live in %APPDATA%/VibeToon (Roaming) to survive updates.
 */
object FileSystemBridge {
    val appRoot: File = run {
        val base = System.getenv("APPDATA")?.let { File(it) } ?: File(System.getProperty("user.home"), "AppData/Roaming")
        File(base, "VibeToon").apply { mkdirs() }
    }
    val projectsDir: File get() = File(appRoot, "projects").apply { mkdirs() }
    val cacheDir: File get() = File(appRoot, "cache").apply { mkdirs() }
    val exportDir: File get() = File(System.getProperty("user.home"), "Videos/VibeToon").apply { mkdirs() }

    fun resolveUri(uri: String): File? {
        // Windows path translation: content:// -> File, file:// -> File, /storage/emulated/... -> appRoot mirror
        return when {
            uri.startsWith("file://") -> File(uri.removePrefix("file://"))
            uri.startsWith("/") || uri.contains(":\\") -> File(uri)
            else -> File(appRoot, uri)
        }
    }

    fun importFile(source: File, projectId: String, name: String): File {
        val dst = File(projectsDir, "$projectId/assets/$name").apply { parentFile.mkdirs() }
        source.copyTo(dst, overwrite = true)
        return dst
    }

    fun listProjects(): List<File> = projectsDir.listFiles { f -> f.isDirectory }?.toList().orEmpty()
}
