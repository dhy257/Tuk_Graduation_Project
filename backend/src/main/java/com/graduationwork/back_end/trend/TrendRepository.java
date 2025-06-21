package com.graduationwork.back_end.trend;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import com.graduationwork.back_end.receipt.model.Item;

public interface TrendRepository extends JpaRepository<Item, Long> {

    @Query(value = """
    SELECT
        SUM(CASE
            WHEN i.created_at BETWEEN DATE_SUB(NOW(), INTERVAL 60 DAY) AND DATE_SUB(NOW(), INTERVAL 30 DAY)
            THEN 1 ELSE 0 END) AS lastMonthCount,
        SUM(CASE
            WHEN i.created_at BETWEEN DATE_SUB(NOW(), INTERVAL 30 DAY) AND NOW()
            THEN 1 ELSE 0 END) AS thisMonthCount
    FROM item i
    WHERE i.name = :name
""", nativeQuery = true)
    Object findPurchaseStatsForIngredient(@Param("name") String ingredientName);
}
