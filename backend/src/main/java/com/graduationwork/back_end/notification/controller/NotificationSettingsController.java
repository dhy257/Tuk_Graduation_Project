package com.graduationwork.back_end.notification.controller;

import com.graduationwork.back_end.notification.dto.NotificationSettingsRequest;
import com.graduationwork.back_end.notification.service.NotificationService;
import com.graduationwork.back_end.notification.service.NotificationSettingsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/notifications/settings")
public class NotificationSettingsController {
    private final NotificationSettingsService settingsService;
    private final NotificationService notificationService;

    @PostMapping("/update")
    public ResponseEntity<String> updateSettings(@RequestBody NotificationSettingsRequest request) {
        settingsService.updateSettings(request.getUserId(), request.getEnable());
        return ResponseEntity.ok("알림 설정이 업데이트되었습니다.");
    }

    @PostMapping("/test")
    public ResponseEntity<String> testNotification(@RequestParam Long userId) {
        notificationService.sendTestNotification(userId);
        return ResponseEntity.ok("푸시 알림 테스트 전송 완료!");
    }
}