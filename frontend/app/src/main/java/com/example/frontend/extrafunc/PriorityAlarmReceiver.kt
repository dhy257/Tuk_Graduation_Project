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

class PriorityAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "우선 소비 알림"
        val message = intent.getStringExtra("message") ?: "알 수 없는 내용"

        // 개별 알람 ID 생성 (기본값: 현재 시간 기반)
        val notificationId = intent.getIntExtra("notificationId", (System.currentTimeMillis() % Int.MAX_VALUE).toInt())

        showNotification(context, title, message, notificationId)
    }

    private fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        val channelId = "priority_expiry_alerts"

        // Android 13 이상에서는 POST_NOTIFICATIONS 권한 확인 후 실행
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return // 권한 없으면 알림 실행 안 함
            }
        }

        // Android 8.0 이상에서 채널 생성 필요
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "우선 소비 알림",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "일주일 내 소비해야 하는 재료 알림"
            }

            val notificationManager = context.getSystemService(NotificationManager::class.java)
            notificationManager?.createNotificationChannel(channel)
        }

        // 알림 클릭 시 앱을 열도록 설정
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // 알림 생성
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.alarm_icon) // 아이콘 설정 (리소스 필요)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // 클릭하면 자동 닫힘
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}