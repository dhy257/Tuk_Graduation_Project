package com.example.frontend.extrafunc.firebase

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.frontend.MainActivity
import com.example.frontend.R
import com.example.frontend.util.SecurePreferences
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // 새로운 토큰 발급될 때마다 로그 찍어보기
        android.util.Log.d("FCM_TOKEN", "New token: $token")
        // 여기서 서버로 토큰 보내도 됨
    }

//    override fun onMessageReceived(remoteMessage: RemoteMessage) {
//        super.onMessageReceived(remoteMessage)
//        remoteMessage.notification?.let {
//            showNotification(it.title ?: "알림", it.body ?: "")
//        }
//    }
override fun onMessageReceived(remoteMessage: RemoteMessage) {
    super.onMessageReceived(remoteMessage)

    val prefs = SecurePreferences.getInstance(applicationContext)
    val isEnabled = prefs.getBoolean("notification_enabled", true)

    android.util.Log.d("FCM_PREF", "알림 설정 상태: $isEnabled")

    if (!isEnabled) {
        android.util.Log.d("FCM", "사용자 설정에 따라 알림 차단됨")
        return
    }

    remoteMessage.notification?.let {
        showNotification(it.title ?: "알림", it.body ?: "")
    }
}

    private fun showNotification(title: String, body: String) {
        val channelId = "default_channel"

        val intent = Intent(this, MainActivity::class.java)  // 알림 클릭 시 MainActivity로 이동
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground) //  앱에 맞는 아이콘 설정
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager = NotificationManagerCompat.from(this)

        val channel = NotificationChannel(
            channelId,
            "Default Channel",
            NotificationManager.IMPORTANCE_HIGH
        )
        notificationManager.createNotificationChannel(channel)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        notificationManager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}