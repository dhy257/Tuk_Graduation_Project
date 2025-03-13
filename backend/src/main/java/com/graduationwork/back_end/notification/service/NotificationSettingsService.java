package com.graduationwork.back_end.notification.service;


import com.graduationwork.back_end.notification.dto.NotificationSettingsRequest;
import com.graduationwork.back_end.notification.entity.UserNotification;
import com.graduationwork.back_end.notification.repository.NotificationSettingsRepository;
import com.graduationwork.back_end.user.User;
import com.graduationwork.back_end.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationSettingsService {

    @Autowired
    private NotificationSettingsRepository notificationSettingsRepository;

    @Autowired
    private UserRepository userRepository;  // 인스턴스로 주입

    public void updateNotificationSettings(NotificationSettingsRequest request) {
        // 주입받은 인스턴스를 사용하여 findById 호출
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));

        UserNotification settings = new UserNotification();
        settings.setUser(user);
        settings.setAlertDays(request.getAlertDays());

        // DB에 저장 (필요에 따라)
        notificationSettingsRepository.save(settings);
    }
}
