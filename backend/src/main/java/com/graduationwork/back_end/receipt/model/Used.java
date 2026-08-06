package com.graduationwork.back_end.receipt.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "used")
public class Used {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "used_id") // DB PK 컬럼명
    private Long usedId;

    @Column(name = "user_id") // DB 컬럼 user_id
    private Long userId;

    @Column(name = "ingredient_name")
    private String ingredientName;

    private String category;

    @Column(name = "used_at")
    private LocalDateTime usedAt = LocalDateTime.now();

    public Used() {}
    public Used(Long userId, String ingredientName, String category) {
        this.userId = userId;
        this.ingredientName = ingredientName;
        this.category = category;
    }

    // getters & setters ...
    public Long getUsedId() { return usedId; }
    public Long getUserId() { return userId; }
    public String getIngredientName() { return ingredientName; }
    public String getCategory() { return category; }
    public LocalDateTime getUsedAt() { return usedAt; }
}
