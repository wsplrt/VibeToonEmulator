package android.graphics

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

/**
 * Desktop shim for android.graphics.Bitmap -> BufferedImage + Skia.
 * Real-time translator: Android Canvas calls -> Java2D / Skiko / OpenGL.
 */
class Bitmap internal constructor(
    val image: BufferedImage,
    val config: Config = Config.ARGB_8888
) {
    enum class Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, RGBA_F16, HARDWARE }
    enum class CompressFormat { JPEG, PNG, WEBP }

    val width: Int get() = image.width
    val height: Int get() = image.height
    val isRecycled: Boolean get() = false
    val byteCount: Int get() = width * height * 4
    val allocationByteCount: Int get() = byteCount

    fun getPixel(x: Int, y: Int): Int = image.getRGB(x, y)
    fun setPixel(x: Int, y: Int, color: Int) { image.setRGB(x, y, color) }
    fun eraseColor(c: Int) {
        val g = image.createGraphics()
        g.color = java.awt.Color(c, true)
        g.fillRect(0, 0, width, height)
        g.dispose()
    }
    fun copyPixelsToBuffer(dst: java.nio.Buffer) {}
    fun compress(format: CompressFormat, quality: Int, stream: java.io.OutputStream): Boolean {
        return ImageIO.write(image, if (format == CompressFormat.PNG) "png" else "jpg", stream)
    }
    fun recycle() {}
    fun isPremultiplied(): Boolean = true

    companion object {
        fun createBitmap(w: Int, h: Int, config: Config): Bitmap =
            Bitmap(BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), config)
        fun createBitmap(src: Bitmap, x: Int, y: Int, w: Int, h: Int, m: Matrix, filter: Boolean): Bitmap {
            val sub = src.image.getSubimage(x, y, w, h)
            return Bitmap(BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB).apply {
                createGraphics().drawImage(sub, 0, 0, null)
            })
        }
        fun createScaledBitmap(src: Bitmap, dstW: Int, dstH: Int, filter: Boolean): Bitmap {
            val out = BufferedImage(dstW, dstH, BufferedImage.TYPE_INT_ARGB)
            val g = out.createGraphics()
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            g.drawImage(src.image, 0, 0, dstW, dstH, null); g.dispose()
            return Bitmap(out)
        }
    }
}

object BitmapFactory {
    data class Options(var inPreferredConfig: Bitmap.Config = Bitmap.Config.ARGB_8888, var inSampleSize: Int = 1, var outWidth: Int = 0, var outHeight: Int = 0)
    fun decodeFile(path: String, opts: Options? = null): Bitmap? = runCatching {
        val img = ImageIO.read(File(path)) ?: return null
        opts?.let { it.outWidth = img.width; it.outHeight = img.height }
        Bitmap(img)
    }.getOrNull()
    fun decodeStream(input: java.io.InputStream, outPadding: android.graphics.Rect? = null, opts: Options? = null): Bitmap? = runCatching {
        val img = ImageIO.read(input) ?: return null
        Bitmap(img)
    }.getOrNull()
    fun decodeByteArray(data: ByteArray, offset: Int, length: Int, opts: Options? = null): Bitmap? = decodeStream(java.io.ByteArrayInputStream(data, offset, length), null, opts)
}
