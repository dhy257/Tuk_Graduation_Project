package com.graduationwork.back_end.notification.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "notification_log")
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // FK: user_id → user.id
    @Column(name = "user_id", nullable = false)
    private Long userId;

    // FK: item_id → item.id
    @Column(name = "item_id", nullable = false)
    private Long itemId;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt = LocalDateTime.now();

    @Column(name = "message", nullable = false)
    private String message;

    // 기본 생성자
    public NotificationLog() {
    }

    // 인자를 받는 생성자 추가 (더 편리)
    public NotificationLog(Long userId, Long itemId, String message) {
        this.userId = userId;
        this.itemId = itemId;
        this.message = message;
        this.sentAt = LocalDateTime.now();
    }

    // Getters & Setters

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
