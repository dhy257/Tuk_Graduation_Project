package com.graduationwork.back_end.notification.repository;

import com.graduationwork.back_end.notification.entity.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NotificationSettingsRepository extends JpaRepository<UserNotification, Long> {
    Optional<UserNotification> findByUserId(Long userId);
}
