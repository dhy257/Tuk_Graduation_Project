package com.graduationwork.back_end.receipt.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "wasted")
public class Wasted {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wasted_id") // DB PK 컬럼명
    private Long wastedId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "ingredient_name")
    private String ingredientName;

    private String category;

    @Column(name = "discarded_at")
    private LocalDateTime discardedAt = LocalDateTime.now();

    public Wasted() {}
    public Wasted(Long userId, String ingredientName, String category) {
        this.userId = userId;
        this.ingredientName = ingredientName;
        this.category = category;
    }

    // getters & setters ...
    public Long getWastedId() { return wastedId; }
    public Long getUserId() { return userId; }
    public String getIngredientName() { return ingredientName; }
    public String getCategory() { return category; }
    public LocalDateTime getDiscardedAt() { return discardedAt; }
}
