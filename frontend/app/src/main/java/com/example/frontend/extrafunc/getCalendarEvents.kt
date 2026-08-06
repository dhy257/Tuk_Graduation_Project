package com.example.frontend

import android.content.Context
import android.database.Cursor
import android.provider.CalendarContract
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

import java.time.LocalDate
import java.time.ZoneId


fun getCalendarEvents(context: Context, date: LocalDate): List<String> {
    val eventList = mutableListOf<String>()

    // 권한 확인
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) {
        return listOf("캘린더 권한이 필요합니다.")
    }

    val projection = arrayOf(
        CalendarContract.Events.TITLE,
        CalendarContract.Events.DTSTART
    )

    val startMillis = date.atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
    val endMillis = date.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toEpochSecond() * 1000
    val selection = "${CalendarContract.Events.DTSTART} >= ? AND ${CalendarContract.Events.DTSTART} < ?"
    val selectionArgs = arrayOf(startMillis.toString(), endMillis.toString())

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
            eventList.add(title)
        }
    }

    return if (eventList.isEmpty()) listOf("일정이 없습니다.") else eventList
}

fun checkCalendarPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
}