package com.graduationwork.back_end.notification.service;

import org.springframework.stereotype.Service;

@Service
public class PushNotificationService {
    public void sendPushNotification(String pushToken, String message) {
        // 실제 푸쉬 알림 전송 로직(예: Firebase Cloud Messaging API 연동 등)을 구현할 수 있습니다.
        System.out.println("푸쉬 알림 전송 -> 토큰: " + pushToken + ", 메시지: " + message);
    }
}
