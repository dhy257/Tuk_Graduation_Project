package com.graduationwork.back_end.cart.entity;

import com.graduationwork.back_end.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "cart_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto Increment 적용
    private Long id; // cartItemId -> id로 변경

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String itemName;

    @Column(name = "added_at", updatable = false)
    private LocalDateTime addedAt;
}
