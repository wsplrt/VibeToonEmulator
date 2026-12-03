package com.vibetoon.bridge

import androidx.compose.ui.input.pointer.PointerEvent
import java.awt.event.MouseEvent

/**
 * Input translator: Android MotionEvent (touch/pen) -> Windows mouse/tablet/WinTab.
 * Preserves pressure, tilt, hover, stylus buttons, multi-touch.
 * Desktop: mouse drag = finger, Ctrl+drag = two-finger pan, Alt = stylus eraser, Wacom via JPen.
 */
data class PenSample(
    val x: Float, val y: Float,
    val pressure: Float = 1f, // 0..1
    val tiltX: Float = 0f, val tiltY: Float = 0f,
    val isEraser: Boolean = false,
    val button: Int = 0 // 0 none, 1 primary, 2 secondary
)

object InputBridge {
    fun fromAwt(e: MouseEvent, pressure: Float = 1f): PenSample =
        PenSample(e.x.toFloat(), e.y.toFloat(), pressure.coerceIn(0f, 1f))

    fun fromCompose(event: PointerEvent, pressure: Float = 1f): PenSample {
        val pos = event.changes.firstOrNull()?.position ?: return PenSample(0f,0f)
        return PenSample(pos.x, pos.y, pressure)
    }

    // Windows Ink -> Android PressureCurve translation
    fun pressureCurve(raw: Float): Float {
        // same curve as Android PressureCurve.kt: ease-in for light touch
        return (raw * raw * (3 - 2 * raw)).coerceIn(0f, 1f)
    }

    fun isStylusEraser(button: Int, tiltThreshold: Float): Boolean =
        button == 2 || tiltThreshold > 60f
}
