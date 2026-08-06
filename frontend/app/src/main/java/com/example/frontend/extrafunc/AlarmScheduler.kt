package com.example.frontend

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent

import com.example.frontend.screen.Ingredient

import java.time.ZoneId

fun scheduleExpiryAlarm(context: Context, ingredient: Ingredient) {
    val sharedPreferences = context.getSharedPreferences("AlarmSettings", Context.MODE_PRIVATE)
    val daysBeforeAlarm = sharedPreferences.getInt("daysBeforeAlarm", 3)
    val alarmRepeatDays = sharedPreferences.getInt("alarmRepeatDays", 1)

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val expiryDate = ingredient.expiryDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val alarmTime = expiryDate - (daysBeforeAlarm * 24 * 60 * 60 * 1000) // 유통기한 N일 전

    val intent = Intent(context, AlarmReceiver::class.java).apply {
        putExtra("ingredientName", ingredient.name)
        putExtra("expiryDate", ingredient.expiryDate.toString())
    }

    val pendingIntent = PendingIntent.getBroadcast(
        context, ingredient.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT
    )

    // 알람 설정 (반복 주기에 따라)
    alarmManager.setRepeating(
        AlarmManager.RTC_WAKEUP,
        alarmTime,
        (alarmRepeatDays * 24 * 60 * 60 * 1000).toLong(), // 반복 주기 적용
        pendingIntent
    )
}
