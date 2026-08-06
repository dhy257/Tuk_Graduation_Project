package com.graduationwork.back_end.cart.dto;

import lombok.Getter;

@Getter
public class CartRequest {
    private Long userId;
    private String itemName;
}
