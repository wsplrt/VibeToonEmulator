package android.view
class MotionEvent {
    companion object { const val ACTION_DOWN=0; const val ACTION_MOVE=2; const val ACTION_UP=1 }
    fun getX(): Float = 0f; fun getY(): Float = 0f; fun getPressure(): Float = 1f
}
object Gravity
class WindowManager { class LayoutParams { companion object { const val LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS=3; const val LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES=1 } ; var layoutInDisplayCutoutMode:Int=0 } }
class Choreographer { companion object { fun getInstance()=Choreographer() }; fun postFrameCallback(c: FrameCallback){}; interface FrameCallback { fun doFrame(t:Long) } }
object PixelCopy
object EGL14 { const val EGL_DEFAULT_DISPLAY=0 }
class EGLConfig; class EGLSurface; class EGLExt; class GLSurfaceView { fun onPause(){}; fun onResume(){} }
class KeyEvent(val keyCode:Int, val repeatCount:Int=0) { val isCtrlPressed=false; val isShiftPressed=false }
