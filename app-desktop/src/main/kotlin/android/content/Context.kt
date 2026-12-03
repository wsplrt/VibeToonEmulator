package android.content

import java.io.File

/**
 * Android Context -> Windows filesystem translator.
 * filesDir -> %APPDATA%/VibeToon, cacheDir -> %LOCALAPPDATA%/VibeToon/Cache
 */
open class Context {
    open val filesDir: File get() = File(System.getProperty("user.home"), "AppData/Roaming/VibeToon/files").apply { mkdirs() }
    open val cacheDir: File get() = File(System.getProperty("java.io.tmpdir"), "VibeToonCache").apply { mkdirs() }
    open val externalCacheDir: File? get() = cacheDir
    open val packageName: String = "com.vibetoon"
    open fun getSystemService(name: String): Any? = null
    open fun getSharedPreferences(name: String, mode: Int): SharedPreferences = InMemoryPrefs()
    companion object {
        const val MODE_PRIVATE = 0
        const val CLIPBOARD_SERVICE = "clipboard"
        const val ACTIVITY_SERVICE = "activity"
        const val NOTIFICATION_SERVICE = "notification"
    }
}
class ContextWrapper(base: Context): Context() {
    override val filesDir: File = base.filesDir
    override val cacheDir: File = base.cacheDir
}
interface SharedPreferences {
    fun getString(key: String, def: String?): String?
    fun getInt(key: String, def: Int): Int
    fun getBoolean(key: String, def: Boolean): Boolean
    fun getFloat(key: String, def: Float): Float
    fun getLong(key: String, def: Long): Long
    fun edit(): Editor
    interface Editor {
        fun putString(k:String, v:String?): Editor
        fun putInt(k:String, v:Int): Editor
        fun putBoolean(k:String, v:Boolean): Editor
        fun putFloat(k:String, v:Float): Editor
        fun putLong(k:String, v:Long): Editor
        fun remove(k:String): Editor
        fun apply()
        fun commit(): Boolean
    }
}
class InMemoryPrefs: SharedPreferences {
    private val map = mutableMapOf<String, Any?>()
    override fun getString(k:String, d:String?) = map[k] as? String ?: d
    override fun getInt(k:String, d:Int) = map[k] as? Int ?: d
    override fun getBoolean(k:String, d:Boolean) = map[k] as? Boolean ?: d
    override fun getFloat(k:String, d:Float) = map[k] as? Float ?: d
    override fun getLong(k:String, d:Long) = map[k] as? Long ?: d
    override fun edit() = object: SharedPreferences.Editor {
        override fun putString(k:String,v:String?) = apply { map[k]=v }
        override fun putInt(k:String,v:Int)=apply{map[k]=v}
        override fun putBoolean(k:String,v:Boolean)=apply{map[k]=v}
        override fun putFloat(k:String,v:Float)=apply{map[k]=v}
        override fun putLong(k:String,v:Long)=apply{map[k]=v}
        override fun remove(k:String)=apply{map.remove(k)}
        override fun apply(){}
        override fun commit()=true
    }
}
data class Intent(var action: String? = null) {
    private val extras = mutableMapOf<String, String>()
    fun getStringExtra(k:String)= extras[k]
    fun putExtra(k:String, v:String){ extras[k]=v }
}
class ClipData {
    companion object { fun newPlainText(label:String, text:String): ClipData = ClipData() }
}
class ClipboardManager { fun setPrimaryClip(c: ClipData){ java.awt.Toolkit.getDefaultToolkit().systemClipboard.setContents(java.awt.datatransfer.StringSelection(""), null) } }
class ContentResolver
class Resources { val configuration = android.content.res.Configuration() }
object res { class Configuration(var screenWidthDp:Int=1920, var screenHeightDp:Int=1080, var densityDpi:Int=160, var smallestScreenWidthDp:Int=600) }
