package com.graduationwork.back_end.notification.controller;

import com.graduationwork.back_end.notification.dto.NotificationSettingsRequest;
import com.graduationwork.back_end.notification.service.NotificationSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notification/settings")
public class NotificationSettingsController {

    @Autowired
    private NotificationSettingsService notificationSettingsService;

    // PUT /notification/settings 로 알림 설정을 업데이트합니다.
    @PutMapping
    public ResponseEntity<String> updateNotificationSettings(@RequestBody NotificationSettingsRequest request) {
        notificationSettingsService.updateNotificationSettings(request);
        return ResponseEntity.ok("알림 설정 업데이트 성공");
    }
}
