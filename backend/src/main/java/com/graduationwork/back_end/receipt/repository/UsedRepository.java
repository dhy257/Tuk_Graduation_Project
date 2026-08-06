package com.graduationwork.back_end.receipt.repository;

import com.graduationwork.back_end.receipt.model.Used;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface UsedRepository extends JpaRepository<Used, Long> {

    // ✅ used 테이블에 새로운 데이터 삽입하는 메서드
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO used (user_id, ingredient_name, category) VALUES (:userId, :ingredientName, :category)", nativeQuery = true)
    void saveUsedItem(Long userId, String ingredientName, String category);
}
