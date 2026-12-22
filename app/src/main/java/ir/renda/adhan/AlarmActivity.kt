package ir.renda.adhan

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class AlarmActivity:Activity(){override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or android.view.WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);val l=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(32,32,32,32);setBackgroundColor(0xFF080808.toInt())};val t=TextView(this).apply{text="اذان صبح";textSize=34f;setTextColor(0xFFD4AF37.toInt());gravity=Gravity.CENTER};val b=Button(this).apply{text="توقف اذان و هشدار";setOnClickListener{stopService(Intent(this@AlarmActivity,AdhanService::class.java));finish()}};l.addView(t);l.addView(b);setContentView(l)}}
