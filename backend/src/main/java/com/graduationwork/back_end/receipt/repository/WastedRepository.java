package com.graduationwork.back_end.receipt.repository;

import com.graduationwork.back_end.receipt.model.Wasted;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface WastedRepository extends JpaRepository<Wasted, Long> {

    // ✅ wasted 테이블에 새로운 데이터 삽입하는 메서드
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO wasted (user_id, ingredient_name, category) VALUES (:userId, :ingredientName, :category)", nativeQuery = true)
    void saveWastedItem(@Param("userId") Long userId, @Param("ingredientName") String ingredientName, @Param("category") String category);

    // ✅ 카테고리별 버림 개수
    @Query("SELECT w.category, COUNT(w) FROM Wasted w WHERE w.userId = :userId GROUP BY w.category")
    List<Object[]> countWastedByCategory(@Param("userId") Long userId);

    // ✅ 특정 카테고리 안의 재료별 버림 개수
    @Query("SELECT w.ingredientName, COUNT(w) FROM Wasted w WHERE w.userId = :userId AND w.category = :category GROUP BY w.ingredientName")
    List<Object[]> countWastedByIngredientName(@Param("userId") Long userId, @Param("category") String category);
}
