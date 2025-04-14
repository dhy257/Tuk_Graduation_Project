package com.graduationwork.back_end.receipt.dto;

import com.graduationwork.back_end.receipt.model.Item;
import com.graduationwork.back_end.receipt.model.ItemStatus;
import java.time.LocalDateTime;


public class ItemDto {
    private Long id;
    private Long userId;
    private String name;
    private String category;
    private String expirationDate;
    private String status;
    private LocalDateTime createdAt;



    // 🔥 새로 추가할 생성자 (Item 객체를 직접 받을 수 있도록)
    public ItemDto(Item item) {
        this.id = item.getId(); // ← 여기 추가!
        this.userId = item.getUserId();
        this.name = item.getName();
        this.category = item.getCategory();
        this.expirationDate = item.getExpirationDate() != null ? item.getExpirationDate().toString() : null;
        this.status = item.getStatus().toString();
        this.createdAt = item.getCreatedAt();
    }

    // ✅ Getter 추가 (JSON 직렬화를 위해 필요할 수 있음)

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Long getUserId() { return userId; }
    public String getCategory() {
        return category;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
