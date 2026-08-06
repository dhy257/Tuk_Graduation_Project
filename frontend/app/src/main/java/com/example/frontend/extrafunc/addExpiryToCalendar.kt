package com.example.frontend

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract

import com.example.frontend.screen.Ingredient


fun addExpiryToCalendar(context: Context, ingredients: List<Ingredient>) {
    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, "유통기한 임박")
        putExtra(
            CalendarContract.Events.DESCRIPTION,
            ingredients.joinToString("\n") { it.name }
        )
        putExtra(CalendarContract.Events.ALL_DAY, true)
    }

    context.startActivity(intent)
}