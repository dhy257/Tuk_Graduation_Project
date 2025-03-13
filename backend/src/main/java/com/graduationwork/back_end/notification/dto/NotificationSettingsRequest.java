package com.graduationwork.back_end.notification.dto;

public class NotificationSettingsRequest {
    private Long userId;
    private int alertDays;

    // Getters & Setters
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public int getAlertDays() {
        return alertDays;
    }
    public void setAlertDays(int alertDays) {
        this.alertDays = alertDays;
    }
}
