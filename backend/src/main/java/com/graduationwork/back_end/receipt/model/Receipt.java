package com.graduationwork.back_end.receipt.model;

import com.graduationwork.back_end.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;


@Entity
@Table(name = "receipt")
public class Receipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")  // DB 기본키 컬럼 "id"
    private Long id;

    // ManyToOne 관계 : Receipt는 User에 속함 (참조 컬럼: user_id → user.id)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Lob
    @Column(name = "receipt_image", nullable = false)
    private String receiptImage;

    @Lob
    @Column(name = "receipt_text",columnDefinition = "LONGTEXT")
    private String receiptText;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Receipt와 연관된 Item 목록
    @OneToMany(mappedBy = "receipt", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Item> items;

    // Getters & Setters
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public String getReceiptImage() {
        return receiptImage;
    }
    public void setReceiptImage(String receiptImage) {
        this.receiptImage = receiptImage;
    }
    public String getReceiptText() {
        return receiptText;
    }
    public void setReceiptText(String receiptText) {
        this.receiptText = receiptText;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public List<Item> getItems() {
        return items;
    }
    public void setItems(List<Item> items) {
        this.items = items;
    }
}
