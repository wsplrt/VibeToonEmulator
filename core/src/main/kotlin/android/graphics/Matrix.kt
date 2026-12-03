package android.graphics
class Matrix { 
    private val awt = java.awt.geom.AffineTransform()
    fun setTranslate(dx: Float, dy: Float) { awt.setToTranslation(dx.toDouble(), dy.toDouble()) }
    fun postScale(sx: Float, sy: Float) { awt.scale(sx.toDouble(), sy.toDouble()) }
    fun setScale(sx: Float, sy: Float) { awt.setToScale(sx.toDouble(), sy.toDouble()) }
    fun postTranslate(dx: Float, dy: Float) { awt.translate(dx.toDouble(), dy.toDouble()) }
}
