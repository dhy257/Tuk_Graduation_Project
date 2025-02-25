package com.example.frontend

import android.content.Context
import android.database.Cursor
import android.provider.CalendarContract
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class PriorityEvent(
    val title: String,
    val expiryDate: LocalDate
)

fun getPriorityCalendarEvents(context: Context): List<PriorityEvent> {
    val sharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    val priorityConsumptionEnabled = sharedPreferences.getBoolean("priority_consumption", false)
    val daysBeforeAlarm = sharedPreferences.getInt("daysBeforeAlarm", 7) // 기본값 7일

    if (!priorityConsumptionEnabled) return emptyList() // 우선 소비 기능이 꺼져 있으면 실행 안 함

    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
        return emptyList() // 캘린더 권한 없으면 빈 리스트 반환
    }

    val today = LocalDate.now()
    val startMillis = today.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
    val endMillis = today.plusDays(daysBeforeAlarm.toLong()).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000

    val projection = arrayOf(
        CalendarContract.Events.TITLE,
        CalendarContract.Events.DTSTART
    )

    val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} < ?"
    val selectionArgs = arrayOf(startMillis.toString(), endMillis.toString())

    val priorityEvents = mutableListOf<PriorityEvent>()

    val cursor: Cursor? = context.contentResolver.query(
        CalendarContract.Events.CONTENT_URI,
        projection,
        selection,
        selectionArgs,
        null
    )

    cursor?.use {
        while (it.moveToNext()) {
            val title = it.getString(0)
            val eventDateMillis = it.getLong(1)
            val eventDate = LocalDate.ofEpochDay(eventDateMillis / (1000 * 60 * 60 * 24))

            val daysUntilExpiry = ChronoUnit.DAYS.between(today, eventDate).toInt()
            if (daysUntilExpiry in 1..daysBeforeAlarm) {
                priorityEvents.add(PriorityEvent(title, eventDate))
            }
        }
    }

    return priorityEvents.sortedBy { it.expiryDate } // 유통기한 순으로 정렬
}

//fun checkCalendarPermission(context: Context): Boolean {
//    return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
//}