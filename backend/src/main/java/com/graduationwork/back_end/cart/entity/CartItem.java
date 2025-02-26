package com.graduationwork.back_end.cart.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import com.graduationwork.back_end.User;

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
