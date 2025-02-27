package com.graduationwork.back_end.receipt.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "used")
public class Used {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String ingredientName;
    private String category;
    private LocalDateTime usedAt = LocalDateTime.now();

    public Used() {}

    public Used(Long userId, String ingredientName, String category) {
        this.userId = userId;
        this.ingredientName = ingredientName;
        this.category = category;
    }

    // Getter & Setter
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getIngredientName() { return ingredientName; }
    public String getCategory() { return category; }
    public LocalDateTime getUsedAt() { return usedAt; }
}
