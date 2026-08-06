package com.graduationwork.back_end.notification.service;

import com.google.firebase.messaging.FirebaseMessagingException;
import com.graduationwork.back_end.notification.NotificationCandidate;
import com.graduationwork.back_end.notification.model.NotificationLog;
import com.graduationwork.back_end.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final PushNotificationService pushNotificationService;
    private final NotificationLogRepository logRepository;

    public void sendNotification(NotificationCandidate candidate) {
        try {
            pushNotificationService.sendPushNotification(candidate);
            logRepository.save(NotificationLog.builder()
                    .userId(candidate.getUserId())
                    .title(candidate.getTitle())
                    .message(candidate.getBody())
                    .build());
        } catch (FirebaseMessagingException e) {
            e.printStackTrace();
            throw new RuntimeException("푸시 알림 전송 실패", e);
        }
    }

    public void sendTestNotification(Long userId) {
        NotificationCandidate candidate = NotificationCandidate.builder()
                .userId(userId)
                .title("푸시 알림 테스트")
                .body("백엔드에서 보낸 테스트 알림입니다.")
                .build();

        sendNotification(candidate);
    }
}

