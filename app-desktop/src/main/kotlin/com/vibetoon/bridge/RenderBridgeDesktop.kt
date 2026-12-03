package com.vibetoon.bridge

import com.vibetoon.nativebridge.RenderNative
import java.awt.Canvas
import java.awt.Graphics

/**
 * Desktop OpenGL bridge: Android GLSurfaceView + GLESv3 -> Desktop GL 4.3 / ANGLE.
 * Same C++ Renderer.cpp is used (GLESv3 calls -> GL 4.3 is superset). Shaders recompiled for #version 330.
 * UploadQueue.cpp: Bitmap upload -> glTexSubImage2D on Windows (no jnigraphics, use ByteBuffer).
 */
class RenderBridgeDesktop(private val canvas: Canvas) {
    private var renderer: Long = 0
    private var glInitialized = false

    fun initGL(): Int {
        renderer = RenderNative.create()
        // On Windows we create GL context via JOGL/LWJGL; here we delegate to AWT Canvas
        val maxTex = RenderNative.initGL(renderer)
        glInitialized = true
        RenderNative.setTextureBudget(renderer, (512L * 1024 * 1024)) // 512 MB budget like Android
        return maxTex
    }

    fun setViewport(w: Int, h: Int) { if (glInitialized) RenderNative.setViewport(renderer, w, h) }
    fun setCanvas(w: Int, h: Int) { if (glInitialized) RenderNative.setCanvas(renderer, w, h) }
    fun setScene(ops: IntArray, params: FloatArray) { if (glInitialized) RenderNative.setScene(renderer, ops, params) }
    fun setCamera(zoom: Float, panX: Float, panY: Float, rot: Float) {
        if (glInitialized) RenderNative.setCamera(renderer, zoom, panX, panY, rot, false, false)
    }
    fun destroy() { if (renderer != 0L) { RenderNative.destroy(renderer); renderer = 0 } }

    // Windows HiDPI: scale = GetDpiForWindow / 96
    fun dpiScale(): Float {
        val tk = java.awt.Toolkit.getDefaultToolkit()
        return if (tk.screenResolution != 96) tk.screenResolution / 96f else 1f
    }
}
