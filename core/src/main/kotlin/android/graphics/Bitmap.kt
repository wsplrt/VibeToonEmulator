package android.graphics

import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

class Bitmap internal constructor(val image: BufferedImage, val config: Config = Config.ARGB_8888) {
    enum class Config { ALPHA_8, RGB_565, ARGB_4444, ARGB_8888, RGBA_F16, HARDWARE }
    enum class CompressFormat { JPEG, PNG, WEBP }
    val width: Int get() = image.width
    val height: Int get() = image.height
    fun getPixel(x: Int, y: Int): Int = image.getRGB(x, y)
    fun setPixel(x: Int, y: Int, color: Int) { image.setRGB(x, y, color) }
    fun recycle() {}
    companion object {
        fun createBitmap(w: Int, h: Int, config: Config): Bitmap =
            Bitmap(BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB), config)
    }
}
class Rect(var left: Int = 0, var top: Int = 0, var right: Int = 0, var bottom: Int = 0)
