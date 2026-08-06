package com.graduationwork.back_end.receipt.repository;

import com.graduationwork.back_end.notification.NotificationCandidate;
import com.graduationwork.back_end.receipt.model.ItemStatus;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.graduationwork.back_end.receipt.model.Item;
import com.graduationwork.back_end.receipt.model.ItemStatus;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    List<Item> findByStatusAndReceipt_User_Id(ItemStatus status, Long userId);

    @Query(value = "SELECT i.id AS itemId, i.name AS itemName, i.expiration_date AS expirationDate, " +
            "u.id AS userId, u.push_token AS pushToken, u.timezone AS timezone, " +
            "un.alert_days AS alertDays " +
            "FROM item i " +
            "JOIN receipt r ON i.receipt_id = r.id " +
            "JOIN user u ON r.user_id = u.id " +
            "JOIN user_notification un ON u.id = un.user_id " +
            "WHERE i.status = '보관중'", nativeQuery = true)
    List<NotificationCandidate> findNotificationCandidates();

    // 특정 날짜에 유통기한이 만료되는 식재료 조회
    List<Item> findByExpirationDate(LocalDate expirationDate);

    // 특정 월에 유통기한이 만료되는 날짜 목록 조회
    @Query("SELECT DISTINCT i.expirationDate FROM Item i WHERE YEAR(i.expirationDate) = :year AND MONTH(i.expirationDate) = :month")
    List<LocalDate> findDistinctExpirationDates(int year, int month);
}
