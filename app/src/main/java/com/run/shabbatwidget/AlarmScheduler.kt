package com.run.shabbatwidget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object AlarmScheduler {

    private const val PREF_NAME = "shabbat_alarm_prefs"
    private const val KEY_CITY = "city_id"
    private const val KEY_CANDLE = "candle_on"
    private const val KEY_HAVDALAH = "havdalah_on"
    private const val KEY_LEAD = "lead_mins"

    fun savePrefs(context: Context, cityId: String, candleOn: Boolean, havdalahOn: Boolean, leadMins: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
            .putString(KEY_CITY, cityId)
            .putBoolean(KEY_CANDLE, candleOn)
            .putBoolean(KEY_HAVDALAH, havdalahOn)
            .putInt(KEY_LEAD, leadMins)
            .apply()
    }

    fun scheduleAllFromSeed(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val candleOn = prefs.getBoolean(KEY_CANDLE, true)
        val havdalahOn = prefs.getBoolean(KEY_HAVDALAH, true)
        val leadMins = prefs.getInt(KEY_LEAD, 15)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val jsonText = context.assets.open("shabbat_alarms_seed.json").bufferedReader().use { it.readText() }
        val arr = JSONArray(jsonText)

        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Seoul")
        }
        val nowMs = System.currentTimeMillis()
        val leadMs = leadMins * 60_000L

        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val title = obj.getString("title")

            if (candleOn) {
                val candleMs = (fmt.parse(obj.getString("candle"))?.time ?: 0L) - leadMs
                val reqCode = 10_000 + i
                if (candleMs > nowMs) {
                    scheduleExact(
                        context, alarmManager, reqCode, candleMs,
                        "🕯 샤밧 촛불 점화 알람",
                        "$title · 곧 샤밧 시작(${leadMins}분 전)입니다."
                    )
                }
            }

            if (havdalahOn) {
                val havMs = (fmt.parse(obj.getString("havdalah"))?.time ?: 0L) - leadMs
                val reqCode = 20_000 + i
                if (havMs > nowMs) {
                    scheduleExact(
                        context, alarmManager, reqCode, havMs,
                        "✨ 샤밧 종료(하브달라) 알람",
                        "$title · 샤밧 종료(${leadMins}분 전)입니다. 샤부아 토브!"
                    )
                }
            }
        }
    }

    private fun scheduleExact(
        context: Context,
        alarmManager: AlarmManager,
        reqCode: Int,
        triggerAtMillis: Long,
        notifTitle: String,
        notifBody: String
    ) {
        val intent = Intent(context, ShabbatAlarmReceiver::class.java).apply {
            putExtra("title", notifTitle)
            putExtra("body", notifBody)
            putExtra("id", reqCode)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }
}
