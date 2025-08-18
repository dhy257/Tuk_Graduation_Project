package com.example.frontend.extrafunc.firebase

import com.example.frontend.model.FridgeItem
import java.time.LocalDate
import java.time.temporal.ChronoUnit

fun getExpiringItemsSoon(items: List<FridgeItem>): List<FridgeItem> {
    val today = LocalDate.now()
    return items.filter {
        val expDate = LocalDate.parse(it.expirationDate)
        val daysLeft = ChronoUnit.DAYS.between(today, expDate)
        daysLeft in 0..3  // 오늘 ~ 3일 이내
    }
}