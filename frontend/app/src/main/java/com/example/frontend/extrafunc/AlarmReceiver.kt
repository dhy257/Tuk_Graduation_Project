package com.example.frontend

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val ingredientName = intent.getStringExtra("ingredientName") ?: "알 수 없음"
        val expiryDate = intent.getStringExtra("expiryDate") ?: "날짜 없음"

        //개별 알람 ID 생성 (기본값: 현재 시간 기반)
        val notificationId = intent.getIntExtra("notificationId", (System.currentTimeMillis() % Int.MAX_VALUE).toInt())

        showNotification(context, ingredientName, expiryDate, notificationId)
    }

    private fun showNotification(context: Context, ingredientName: String, expiryDate: String, notificationId: Int) {
        val channelId = "expiry_alerts"

        //Android 13 이상에서는 POST_NOTIFICATIONS 권한 확인 후 실행
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return //권한 없으면 알림 실행 안 함
            }
        }

        //Android 8.0 이상에서 채널 생성 필요
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "유통기한 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "유통기한이 임박한 재료에 대한 알림"
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }

        //알림 클릭 시 앱을 열도록 설정
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        //알림 생성 (각 재료별 개별 ID 사용)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.alarm_icon) // 아이콘 설정 (리소스 필요)
            .setContentTitle("⏳ 유통기한 임박!")
            .setContentText("$ingredientName - $expiryDate")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // 클릭하면 자동 닫힘
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}