package com.graduationwork.back_end.notification;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationCandidate {
    private Long userId;
    private String fcmToken;
    private String title;
    private String body;
}
