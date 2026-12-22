package ir.renda.adhan

import android.app.*
import android.content.*
import android.media.*
import android.os.*
import androidx.core.app.NotificationCompat

class AdhanService: Service(){
 private var player:MediaPlayer?=null; private var tone:ToneGenerator?=null; private var wakeLock:PowerManager.WakeLock?=null; private val handler=Handler(Looper.getMainLooper())
 private val repeat=object:Runnable{override fun run(){tone?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,900);handler.postDelayed(this,1800)}}
 override fun onCreate(){super.onCreate();AlarmCore.channel(this);wakeLock=(getSystemService(POWER_SERVICE) as PowerManager).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"Adhan:Playback").apply{acquire(4*60*60*1000L)}
  val stop=PendingIntent.getService(this,9,Intent(this,AdhanService::class.java).setAction(AlarmCore.ACTION_STOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val full=PendingIntent.getActivity(this,10,Intent(this,AlarmActivity::class.java),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  val n=NotificationCompat.Builder(this,AlarmCore.CHANNEL).setSmallIcon(android.R.drawable.ic_lock_idle_alarm).setContentTitle("اذان صبح").setContentText("برای توقف هشدار، دکمه توقف را بزنید").setCategory(NotificationCompat.CATEGORY_ALARM).setPriority(NotificationCompat.PRIORITY_MAX).setOngoing(true).setFullScreenIntent(full,true).addAction(android.R.drawable.ic_media_pause,"توقف",stop).build();startForeground(7,n)
  val attrs=AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
  player=MediaPlayer.create(this,R.raw.adhan)?.apply{setAudioAttributes(attrs);setOnCompletionListener{tone=ToneGenerator(AudioManager.STREAM_ALARM,100);handler.post(repeat)};start()}
  if(player==null){tone=ToneGenerator(AudioManager.STREAM_ALARM,100);handler.post(repeat)}
 }
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{if(intent?.action==AlarmCore.ACTION_STOP)stopSelf();return START_STICKY}
 override fun onDestroy(){handler.removeCallbacks(repeat);player?.stop();player?.release();player=null;tone?.release();tone=null;wakeLock?.let{if(it.isHeld)it.release()};wakeLock=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy()}
 override fun onBind(intent:Intent?)=null
}
