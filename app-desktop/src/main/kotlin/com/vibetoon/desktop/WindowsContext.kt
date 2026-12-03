package com.vibetoon.desktop

import android.content.Context
import java.io.File

/**
 * Windows implementation of Android Context.
 * Bridges %APPDATA%, registry (via Preferences), and file picker (via JFileChooser).
 */
class WindowsContext: Context() {
    override val filesDir: File = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "VibeToon/files").apply { mkdirs() }
    override val cacheDir: File = File(System.getProperty("java.io.tmpdir"), "VibeToonCache").apply { mkdirs() }
    private val prefs = java.util.prefs.Preferences.userRoot().node("vibetoon")
    override fun getSystemService(name: String): Any? = when(name) {
        Context.CLIPBOARD_SERVICE -> android.content.ClipboardManager()
        else -> null
    }
}
