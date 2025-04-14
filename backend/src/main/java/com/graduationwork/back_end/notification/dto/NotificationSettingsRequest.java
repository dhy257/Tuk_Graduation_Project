package com.graduationwork.back_end.notification.dto;

import lombok.Data;

@Data
public class NotificationSettingsRequest {
    private Long userId;
    private Boolean enable;
}
