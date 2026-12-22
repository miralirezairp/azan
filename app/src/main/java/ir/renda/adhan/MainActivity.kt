package ir.renda.adhan

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val Gold=Color(0xFFD4AF37); private val Black=Color(0xFF080808)
class MainActivity:ComponentActivity(){
 override fun onResume(){super.onResume();val am=getSystemService(AlarmManager::class.java);if(Build.VERSION.SDK_INT<31 || am.canScheduleExactAlarms()) AlarmCore.schedule(this)}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);AlarmCore.channel(this);if(Build.VERSION.SDK_INT>=33)ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.POST_NOTIFICATIONS),4);setContent{Screen()}}
 @Composable fun Screen(){val prefs=getSharedPreferences("adhan",MODE_PRIVATE);var city by remember{mutableStateOf(prefs.getString("city","تهران")?:"تهران")};var dialog by remember{mutableStateOf(false)};val selected=Cities.all.first{it.name==city};val next=remember(city){FajrCalculator.nextFajr(selected,Cities.zone(selected))};val fmt=DateTimeFormatter.ofPattern("HH:mm")
  MaterialTheme(colorScheme=darkColorScheme(primary=Gold,background=Black,surface=Color(0xFF171717))){Surface(Modifier.fillMaxSize(),color=Black){Column(Modifier.fillMaxSize().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){Text("اذان",color=Gold,fontSize=42.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(8.dp));Text("هشدار هوشمند اذان صبح",color=Color.LightGray);Spacer(Modifier.height(36.dp));Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF171717)),shape=RoundedCornerShape(24.dp)){Column(Modifier.fillMaxWidth().padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("زمان تقریبی اذان بعدی",color=Color.Gray);Text(next.format(fmt),color=Gold,fontSize=56.sp,fontWeight=FontWeight.Bold);Text(city,color=Color.White,fontSize=18.sp);Text("محاسبه با زاویه فجر ۱۸ درجه",color=Color.Gray,fontSize=12.sp)}};Spacer(Modifier.height(24.dp));Button(onClick={dialog=true},colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF292929)),modifier=Modifier.fillMaxWidth()){Text("انتخاب شهر: $city",color=Gold)};Spacer(Modifier.height(12.dp));Button(onClick={prefs.edit().putString("city",city).apply();if(Build.VERSION.SDK_INT>=31){val am=getSystemService(AlarmManager::class.java);if(!am.canScheduleExactAlarms())startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:$packageName"))) else AlarmCore.schedule(this@MainActivity)} else AlarmCore.schedule(this@MainActivity)},colors=ButtonDefaults.buttonColors(containerColor=Gold),modifier=Modifier.fillMaxWidth()){Text("فعال‌سازی اذان روزانه",color=Black,fontWeight=FontWeight.Bold)};Spacer(Modifier.height(12.dp));OutlinedButton(onClick={startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))},modifier=Modifier.fillMaxWidth()){Text("مجوز عبور از حالت مزاحم نشوید",color=Gold)};Spacer(Modifier.height(16.dp));Text("برای عملکرد مطمئن، مجوز هشدار دقیق و عبور از DND را فعال کنید. در بعضی گوشی‌ها محدودیت باتری را نیز غیرفعال کنید.",color=Color.Gray,fontSize=12.sp)}}}
  if(dialog)AlertDialog(onDismissRequest={dialog=false},title={Text("انتخاب شهر")},text={LazyColumn(Modifier.heightIn(max=420.dp)){items(Cities.all){c->Text(c.name,Modifier.fillMaxWidth().clickable{city=c.name;prefs.edit().putString("city",city).apply();dialog=false;AlarmCore.schedule(this@MainActivity)}.padding(14.dp),color=Color.White)}}},confirmButton={TextButton(onClick={dialog=false}){Text("بستن")}},containerColor=Color(0xFF171717),titleContentColor=Gold)
 }
}
