package android.graphics
class Rect(var left: Int = 0, var top: Int = 0, var right: Int = 0, var bottom: Int = 0) { fun width() = right - left; fun height() = bottom - top }
class RectF(var left: Float = 0f, var top: Float = 0f, var right: Float = 0f, var bottom: Float = 0f) { fun width() = right - left; fun height() = bottom - top; fun set(l: Float, t: Float, r: Float, b: Float) { left=l; top=t; right=r; bottom=b } }
