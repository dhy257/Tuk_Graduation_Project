package com.graduationwork.back_end.notification.service;

import com.graduationwork.back_end.notification.model.UserNotification;
import com.graduationwork.back_end.notification.repository.NotificationSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationSettingsService {
    private final NotificationSettingsRepository repository;

    public void updateSettings(Long userId, boolean enable) {
        UserNotification userNotification = repository.findByUserId(userId)
                .orElse(UserNotification.builder()
                        .userId(userId)
                        .enabled(enable)
                        .build());
        userNotification.setEnabled(enable);
        userNotification.setUpdatedAt(LocalDateTime.now());
        repository.save(userNotification);
    }
}