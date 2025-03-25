package com.graduationwork.back_end.receipt.repository;

import com.graduationwork.back_end.receipt.model.Used;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UsedRepository extends JpaRepository<Used, Long> {

    // ✅ used 테이블에 새로운 데이터 삽입하는 메서드
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO used (user_id, ingredient_name, category) VALUES (:userId, :ingredientName, :category)", nativeQuery = true)
    void saveUsedItem(Long userId, String ingredientName, String category);

    // 분석용: 카테고리별 사용 개수
    @Query("SELECT u.category, COUNT(u) FROM Used u WHERE u.userId = :userId GROUP BY u.category")
    List<Object[]> countUsedByCategory(@Param("userId") Long userId);

    // 분석용: 특정 카테고리 안의 재료별 사용 개수
    @Query("SELECT u.ingredientName, COUNT(u) FROM Used u WHERE u.userId = :userId AND u.category = :category GROUP BY u.ingredientName")
    List<Object[]> countUsedByIngredientName(@Param("userId") Long userId, @Param("category") String category);
}
