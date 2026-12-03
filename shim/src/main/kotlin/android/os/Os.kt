package android.os
object Build { object VERSION { const val SDK_INT = 35 } ; object VERSION_CODES { const val P=28; const val R=30; const val TIRAMISU=33 } }
object SystemClock { fun uptimeMillis(): Long = System.currentTimeMillis(); fun elapsedRealtime(): Long = System.nanoTime()/1_000_000 }
class Bundle { private val m=mutableMapOf<String,Any?>(); fun putString(k:String,v:String){m[k]=v}; fun getString(k:String)=m[k] as? String }
class Handler(val looper: Looper) { fun post(r:Runnable)=r.run(); fun postDelayed(r:Runnable, d:Long)=r.run() }
class Looper { companion object { fun getMainLooper()=Looper(); fun myLooper()=Looper() } }
interface IBinder
open class PowerManager { class WakeLock { fun acquire(){ } ; fun release(){ } } }
class HandlerThread
