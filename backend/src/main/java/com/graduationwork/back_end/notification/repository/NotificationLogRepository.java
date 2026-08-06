package com.graduationwork.back_end.notification.repository;
import com.graduationwork.back_end.notification.entity.NotificationLog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {
    boolean existsByUserIdAndItemId(Long userId, Long itemId);
}
