package androidx.core.view
object WindowCompat { fun getInsetsController(w:Any,v:Any)=InsetsController(); fun setDecorFitsSystemWindows(w:Any,b:Boolean){} }
class InsetsController { fun hide(t:Int){}; var isAppearanceLightStatusBars=true; var isAppearanceLightNavigationBars=true; var systemBarsBehavior=0 }
object WindowInsetsCompat { object Type { fun systemBars()=0 } }
object WindowInsetsControllerCompat { const val BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE=1 }
