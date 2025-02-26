package com.graduationwork.back_end.notification.service;

import com.graduationwork.back_end.notification.NotificationCandidate;
import com.graduationwork.back_end.notification.entity.NotificationLog;
import com.graduationwork.back_end.notification.repository.NotificationLogRepository;
import com.graduationwork.back_end.notification.service.PushNotificationService;
import com.graduationwork.back_end.receipt.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private NotificationLogRepository notificationLogRepository;

    @Autowired
    private PushNotificationService pushNotificationService;

    // 매일 자정(서버 기준) 실행; 필요에 따라 cron 표현식을 조정하세요.
    @Scheduled(cron = "0 0 0 * * ?")
    public void checkAndSendNotifications() {
        // ItemRepository의 native query를 통해 푸쉬 알림 대상 데이터를 조회합니다.
        List<NotificationCandidate> candidates = itemRepository.findNotificationCandidates();

        for (NotificationCandidate candidate : candidates) {
            // 사용자의 타임존에 따른 오늘 날짜 계산
            ZoneId userZone = ZoneId.of(candidate.getTimezone());
            LocalDate today = LocalDate.now(userZone);

            // 아이템의 유통기한을 LocalDate로 변환
            LocalDate expirationDate = candidate.getExpirationDate();


            // alertDays 만큼 뺀 날짜를 알림 발송 날짜로 계산
            LocalDate alertDate = expirationDate.minusDays(candidate.getAlertDays());
            if (today.isEqual(alertDate)) {
                // 중복 발송 방지: 이미 알림이 발송된 경우 건너뜁니다.
                boolean alreadySent = notificationLogRepository.existsByUserIdAndItemId(candidate.getUserId(), candidate.getItemId());
                if (!alreadySent) {
                    String message = String.format("알림: '%s' 상품의 유통기한(%s)이 임박했습니다.", candidate.getItemName(), candidate.getExpirationDate());
                    pushNotificationService.sendPushNotification(candidate.getPushToken(), message);
                    NotificationLog log = new NotificationLog(candidate.getUserId(), candidate.getItemId(), message);
                    notificationLogRepository.save(log);
                }
            }
        }
    }
}
