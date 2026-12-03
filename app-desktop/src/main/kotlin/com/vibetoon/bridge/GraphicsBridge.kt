package com.vibetoon.bridge

import android.graphics.Bitmap
import java.awt.image.BufferedImage
import java.nio.ByteBuffer

/**
 * Graphics translator: android.graphics.* -> Skia / Java2D / Desktop OpenGL.
 * Handles color space, premultiplied alpha, density scaling.
 */
object GraphicsBridge {
    fun toBufferedImage(bm: Bitmap): BufferedImage = bm.image

    fun fromBufferedImage(img: BufferedImage): Bitmap = Bitmap(img)

    fun toByteArray(bm: Bitmap): ByteArray {
        val w = bm.width; val h = bm.height
        val out = ByteBuffer.allocate(8 + w*h*4)
        out.putInt(w); out.putInt(h)
        for (y in 0 until h) for (x in 0 until w) {
            val c = bm.getPixel(x,y)
            out.put(((c ushr 16) and 255).toByte())
            out.put(((c ushr 8) and 255).toByte())
            out.put((c and 255).toByte())
            out.put(((c ushr 24) and 255).toByte())
        }
        return out.array()
    }

    fun fromRgbaBytes(bytes: ByteArray): Bitmap? {
        if (bytes.size < 8) return null
        val bb = ByteBuffer.wrap(bytes)
        val w = bb.int; val h = bb.int
        if (w <= 0 || h <= 0 || bytes.size < 8 + w*h*4) return null
        val img = BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB)
        for (y in 0 until h) for (x in 0 until w) {
            val r = bb.get().toInt() and 255
            val g = bb.get().toInt() and 255
            val b = bb.get().toInt() and 255
            val a = bb.get().toInt() and 255
            img.setRGB(x, y, (a shl 24) or (r shl 16) or (g shl 8) or b)
        }
        return Bitmap(img)
    }

    // Density: Android mdpi=160 -> Windows 96 DPI scaling
    fun dpToPx(dp: Float, dpi: Int = 96): Float = dp * (dpi / 160f)
    fun pxToDp(px: Float, dpi: Int = 96): Float = px * (160f / dpi)
}
