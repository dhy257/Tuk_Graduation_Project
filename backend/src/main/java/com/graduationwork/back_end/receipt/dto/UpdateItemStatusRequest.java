package com.graduationwork.back_end.receipt.dto;

public class UpdateItemStatusRequest {
    private Long itemId;
    private Long userId;
    private String status; // 예: "보관중", "사용", "버림"

    public UpdateItemStatusRequest(Long itemId, Long userId, String status) {
        this.itemId = itemId;
        this.userId = userId;
        this.status = status;
    }

    public Long getItemId() {
        return itemId;
    }
    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

    public Long getUserId() { return userId; }
}
