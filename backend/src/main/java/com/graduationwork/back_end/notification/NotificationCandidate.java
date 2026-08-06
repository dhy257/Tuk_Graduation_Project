package com.graduationwork.back_end.notification;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface NotificationCandidate {
    Long getItemId();
    String getItemName();
    LocalDate getExpirationDate();
    Long getUserId();
    String getPushToken();
    String getTimezone();
    int getAlertDays();
}
