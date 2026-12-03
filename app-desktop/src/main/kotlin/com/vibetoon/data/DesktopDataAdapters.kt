package com.vibetoon.data

import com.vibetoon.desktop.WindowsContext
import com.vibetoon.bridge.FileSystemBridge

/**
 * Desktop adapters — reuse Android data classes with Windows paths.
 * These are thin wrappers; real logic lives in core/ and original data/ files.
 * We alias ProjectRepository(ctx: WindowsContext) -> FileSystemBridge.projectsDir
 */

// Re-export for Compose Desktop to avoid importing android.content.Context directly elsewhere
typealias DesktopContext = WindowsContext
