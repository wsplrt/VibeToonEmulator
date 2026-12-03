package android.app
import android.content.Context
open class Application: Context()
open class Activity: Context()
open class Service: Context()
class ActivityManager { val deviceConfigurationInfo = DeviceConfigurationInfo(); class DeviceConfigurationInfo { val reqGlEsVersion = 0x00030000 } }
class NotificationManager { fun createNotificationChannel(c: NotificationChannel){}; fun notify(id:Int,n:Notification){}; fun cancel(id:Int){} }
class NotificationChannel(val id:String, val name:String, val imp:Int)
class Notification
class PendingIntent
object ServiceInfo
