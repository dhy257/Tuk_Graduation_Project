package com.graduationwork.back_end.cart.dto;

import com.graduationwork.back_end.cart.entity.CartItem;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class CartItemResponse {
    private Long cartItemId;
    private String itemName;
    private LocalDateTime addedAt;

    public CartItemResponse(CartItem cartItem) {
        this.cartItemId = cartItem.getId();
        this.itemName = cartItem.getItemName();
        this.addedAt = cartItem.getAddedAt();
    }
}