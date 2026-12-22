package ir.renda.adhan

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.math.*

data class City(val name: String, val lat: Double, val lon: Double)
object Cities {
 fun zone(city: City): ZoneId = ZoneId.of(when(city.name) { "تهران","اصفهان","مشهد","شیراز","تبریز","قم","کرج","اهواز","یزد","بندرعباس" -> "Asia/Tehran"; "کابل","هرات","مزارشریف" -> "Asia/Kabul"; "استانبول","آنکارا" -> "Europe/Istanbul"; "برلین","هامبورگ","مونیخ","نورمبرگ","فرانکفورت","کلن" -> "Europe/Berlin"; "لندن" -> "Europe/London"; "پاریس" -> "Europe/Paris"; "وین" -> "Europe/Vienna"; "زوریخ" -> "Europe/Zurich"; "مکه","مدینه" -> "Asia/Riyadh"; "دبی" -> "Asia/Dubai"; "دوحه" -> "Asia/Qatar"; "نیویورک" -> "America/New_York"; "تورنتو" -> "America/Toronto"; "سیدنی" -> "Australia/Sydney"; else -> ZoneId.systemDefault().id })
 val all = listOf(City("تهران",35.6892,51.3890),City("اصفهان",32.6546,51.6680),City("مشهد",36.2605,59.6168),City("شیراز",29.5918,52.5837),City("تبریز",38.0962,46.2738),City("قم",34.6416,50.8746),City("کرج",35.8400,50.9391),City("اهواز",31.3183,48.6706),City("یزد",31.8974,54.3569),City("بندرعباس",27.1832,56.2666),City("کابل",34.5553,69.2075),City("هرات",34.3529,62.2040),City("مزارشریف",36.7069,67.1122),City("استانبول",41.0082,28.9784),City("آنکارا",39.9334,32.8597),City("برلین",52.5200,13.4050),City("هامبورگ",53.5511,9.9937),City("مونیخ",48.1351,11.5820),City("نورمبرگ",49.4521,11.0767),City("فرانکفورت",50.1109,8.6821),City("کلن",50.9375,6.9603),City("لندن",51.5072,-0.1276),City("پاریس",48.8566,2.3522),City("وین",48.2082,16.3738),City("زوریخ",47.3769,8.5417),City("مکه",21.3891,39.8579),City("مدینه",24.5247,39.5692),City("دبی",25.2048,55.2708),City("دوحه",25.2854,51.5310),City("نیویورک",40.7128,-74.0060),City("تورنتو",43.6532,-79.3832),City("سیدنی",-33.8688,151.2093))
}
object FajrCalculator {
 fun nextFajr(city: City, zone: ZoneId, from: LocalDate = LocalDate.now(zone)): java.time.ZonedDateTime {
  for (offset in 0..2) {
   val date=from.plusDays(offset.toLong()); val n=date.dayOfYear.toDouble(); val g=2.0*Math.PI/365.0*(n-1.0)
   val eq=229.18*(0.000075+0.001868*cos(g)-0.032077*sin(g)-0.014615*cos(2*g)-0.040849*sin(2*g))
   val dec=0.006918-0.399912*cos(g)+0.070257*sin(g)-0.006758*cos(2*g)+0.000907*sin(2*g)-0.002697*cos(3*g)+0.00148*sin(3*g)
   val lat=Math.toRadians(city.lat); val angle=Math.toRadians(-18.0); val ch=(sin(angle)-sin(lat)*sin(dec))/(cos(lat)*cos(dec))
   if(ch !in -1.0..1.0) continue
   val h=Math.toDegrees(acos(ch)); val noon=720.0-4.0*city.lon-eq; val mins=noon-4.0*h
   val result=date.atStartOfDay(ZoneOffset.UTC).plusSeconds((mins*60.0).roundToLong()).withZoneSameInstant(zone)
   if(result.isAfter(java.time.ZonedDateTime.now(zone).plusSeconds(20))) return result
  }
  return from.plusDays(1).atTime(5,0).atZone(zone)
 }
}
