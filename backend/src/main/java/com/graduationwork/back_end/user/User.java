package com.graduationwork.back_end.user;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")  // DB 컬럼명 "id"
    private Long id;  // 자바 필드명

    private String username;
    private String email;
    private String password;

    @Column(name = "push_token")
    private String pushToken;

    private String timezone; // 예: "Asia/Seoul"

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public User() {
        // 기본 생성자
    }

    /**
     * pushToken, timezone도 함께 받는 생성자
     */
    public User(String username, String email, String password, String pushToken, String timezone) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.pushToken = pushToken;
        this.timezone = timezone;
        this.createdAt = LocalDateTime.now();
    }

    // -- Getter / Setter --

    public Long getUserId() {
        return id;
    }
    public void setUserId(Long userId) {
        this.id = userId;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getPushToken() {
        return pushToken;
    }
    public void setPushToken(String pushToken) {
        this.pushToken = pushToken;
    }

    public String getTimezone() {
        return timezone;
    }
    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Persist 시점에 createdAt이 비어 있으면 현재 시간으로 설정
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
