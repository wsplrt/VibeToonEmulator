package android.graphics

import java.awt.Graphics2D
import java.awt.RenderingHints

/**
 * Android Canvas -> Windows GDI+ / Java2D translator.
 * Every draw* call is translated in real-time to Graphics2D + Skiko/GL.
 */
class Canvas {
    private var g2d: Graphics2D? = null
    private var bitmap: Bitmap? = null
    constructor()
    constructor(bitmap: Bitmap) { this.bitmap = bitmap; this.g2d = bitmap.image.createGraphics() as Graphics2D }

    fun setBitmap(b: Bitmap?) {
        g2d?.dispose()
        bitmap = b
        g2d = b?.image?.createGraphics() as? Graphics2D
        g2d?.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
    }
    fun drawColor(color: Int) { g2d?.let { it.background = java.awt.Color(color, true); it.clearRect(0,0, bitmap!!.width, bitmap!!.height) } }
    fun drawRect(l: Float, t: Float, r: Float, b: Float, paint: Paint) { g2d?.let { it.color = java.awt.Color(paint.color, true); it.fillRect(l.toInt(), t.toInt(), (r-l).toInt(), (b-t).toInt()) } }
    fun drawCircle(cx: Float, cy: Float, rad: Float, paint: Paint) { g2d?.let { it.color = java.awt.Color(paint.color, true); it.fillOval((cx-rad).toInt(), (cy-rad).toInt(), (rad*2).toInt(), (rad*2).toInt()) } }
    fun drawPath(path: Path, paint: Paint) { g2d?.let { it.color = java.awt.Color(paint.color, true); it.stroke = java.awt.BasicStroke(paint.strokeWidth); it.draw(path.awtPath) } }
    fun drawBitmap(bm: Bitmap, left: Float, top: Float, p: Paint?) { g2d?.drawImage(bm.image, left.toInt(), top.toInt(), null) }
    fun drawBitmap(bm: Bitmap, src: Rect?, dst: RectF, p: Paint?) { g2d?.drawImage(bm.image, dst.left.toInt(), dst.top.toInt(), dst.width().toInt(), dst.height().toInt(), null) }
    fun save(): Int = 1
    fun restore() {}
    fun translate(dx: Float, dy: Float) { g2d?.translate(dx.toDouble(), dy.toDouble()) }
    fun scale(sx: Float, sy: Float) { g2d?.scale(sx.toDouble(), sy.toDouble()) }
    fun rotate(deg: Float) { g2d?.rotate(Math.toRadians(deg.toDouble())) }
    fun clipRect(r: RectF) { g2d?.clipRect(r.left.toInt(), r.top.toInt(), r.width().toInt(), r.height().toInt()) }
}
open class Paint(flags: Int = 0) {
    var color: Int = Color.BLACK
    var alpha: Int = 255
    var strokeWidth: Float = 1f
    var style: Style = Style.FILL
    var isAntiAlias: Boolean = true
    var strokeCap: Cap = Cap.ROUND
    var strokeJoin: Join = Join.ROUND
    enum class Style { FILL, STROKE, FILL_AND_STROKE }
    enum class Cap { BUTT, ROUND, SQUARE }
    enum class Join { MITER, ROUND, BEVEL }
    var xfermode: PorterDuffXfermode? = null
}
class Path { internal val awtPath = java.awt.geom.Path2D.Float()
    fun moveTo(x: Float, y: Float) = awtPath.moveTo(x.toDouble(), y.toDouble())
    fun lineTo(x: Float, y: Float) = awtPath.lineTo(x.toDouble(), y.toDouble())
    fun quadTo(x1: Float, y1: Float, x2: Float, y2: Float) = awtPath.quadTo(x1.toDouble(), y1.toDouble(), x2.toDouble(), y2.toDouble())
    fun cubicTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) = awtPath.curveTo(x1.toDouble(), y1.toDouble(), x2.toDouble(), y2.toDouble(), x3.toDouble(), y3.toDouble())
    fun close() = awtPath.closePath()
    fun reset() = awtPath.reset()
    fun addRect(r: RectF, dir: Int) { awtPath.append(java.awt.geom.Rectangle2D.Float(r.left, r.top, r.width(), r.height()), false) }
}
class Matrix { private val awt = java.awt.geom.AffineTransform()
    fun setTranslate(dx: Float, dy: Float) { awt.setToTranslation(dx.toDouble(), dy.toDouble()) }
    fun postScale(sx: Float, sy: Float) { awt.scale(sx.toDouble(), sy.toDouble()) }
}
class Rect(var left: Int=0, var top: Int=0, var right: Int=0, var bottom: Int=0) { fun width()=right-left; fun height()=bottom-top }
class RectF(var left: Float=0f, var top: Float=0f, var right: Float=0f, var bottom: Float=0f) { fun width()=right-left; fun height()=bottom-top; fun set(l:Float,t:Float,r:Float,b:Float){left=l;top=t;right=r;bottom=b} }
object Color { const val BLACK=-16777216; const val WHITE=-1; const val TRANSPARENT=0; const val RED=-65536; fun argb(a:Int,r:Int,g:Int,b:Int)=(a shl 24) or (r shl 16) or (g shl 8) or b; fun alpha(c:Int)=(c ushr 24) and 255 }
class PorterDuffXfermode(val mode: PorterDuff.Mode)
object PorterDuff { enum class Mode { CLEAR, SRC, DST, SRC_OVER, DST_OVER, SRC_IN, DST_IN, SRC_OUT, DST_OUT, SRC_ATOP, DST_ATOP, XOR, DARKEN, LIGHTEN, MULTIPLY, SCREEN } }
class Typeface
class TextPaint(flags:Int=0): Paint(flags) { var textSize: Float = 12f; var typeface: Typeface? = null }
class PorterDuffColorFilter
