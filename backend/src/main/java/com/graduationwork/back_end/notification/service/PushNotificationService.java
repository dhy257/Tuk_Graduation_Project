package com.graduationwork.back_end.notification.service;


import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;
import com.graduationwork.back_end.notification.NotificationCandidate;
import org.springframework.stereotype.Service;
import com.google.firebase.messaging.FirebaseMessagingException;


@Service
public class PushNotificationService {
    public void sendPushNotification(NotificationCandidate candidate) throws FirebaseMessagingException {
        if (candidate.getFcmToken() == null || candidate.getFcmToken().isBlank()) {
            throw new IllegalArgumentException("FCM 토큰이 없습니다.");
        }

        Message message = Message.builder()
                .setToken(candidate.getFcmToken())
                .setNotification(Notification.builder()
                        .setTitle(candidate.getTitle())
                        .setBody(candidate.getBody())
                        .build())
                .build();

        String response = FirebaseMessaging.getInstance().send(message);
        System.out.println("FCM 응답: " + response);
    }
}