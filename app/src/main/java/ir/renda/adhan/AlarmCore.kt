package ir.renda.adhan

import android.app.*
import android.content.*
import android.os.Build
import java.time.ZoneId

object AlarmCore {
 const val CHANNEL="adhan_alarm"; const val ACTION_STOP="ir.renda.adhan.STOP"
 fun schedule(context: Context) {
  val p=context.getSharedPreferences("adhan",Context.MODE_PRIVATE); val name=p.getString("city","تهران")?:"تهران"; val city=Cities.all.firstOrNull{it.name==name}?:Cities.all.first(); val time=FajrCalculator.nextFajr(city,Cities.zone(city))
  p.edit().putLong("next_fajr",time.toInstant().toEpochMilli()).apply()
  val i=Intent(context,AlarmReceiver::class.java); val pi=PendingIntent.getBroadcast(context,1001,i,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE); val am=context.getSystemService(AlarmManager::class.java)
  if(Build.VERSION.SDK_INT>=31 && !am.canScheduleExactAlarms()) return
  am.setAlarmClock(AlarmManager.AlarmClockInfo(time.toInstant().toEpochMilli(),pi),pi)
 }
 fun channel(context: Context) { if(Build.VERSION.SDK_INT>=26) { val c=NotificationChannel(CHANNEL,"هشدار اذان",NotificationManager.IMPORTANCE_HIGH); c.description="پخش اذان صبح و هشدار تا توقف دستی"; c.setBypassDnd(true); c.lockscreenVisibility=Notification.VISIBILITY_PUBLIC; context.getSystemService(NotificationManager::class.java).createNotificationChannel(c) } }
}
class AlarmReceiver: BroadcastReceiver(){ override fun onReceive(context:Context,intent:Intent?){ val s=Intent(context,AdhanService::class.java); if(Build.VERSION.SDK_INT>=26) context.startForegroundService(s) else context.startService(s); AlarmCore.schedule(context) } }
class BootReceiver: BroadcastReceiver(){ override fun onReceive(context:Context,intent:Intent?){ AlarmCore.schedule(context) } }
