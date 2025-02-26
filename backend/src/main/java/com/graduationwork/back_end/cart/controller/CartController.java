package com.graduationwork.back_end.cart.controller;

import com.graduationwork.back_end.cart.dto.CartItemResponse;
import com.graduationwork.back_end.cart.dto.CartRequest;
import com.graduationwork.back_end.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")  // ✅ API 전용 경로로 변경
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(@RequestBody CartRequest request) {
        cartService.addToCart(request.getUserId(), request.getItemName());
        return ResponseEntity.ok("장바구니에 추가되었습니다.");
    }

    @GetMapping("/{userId}")  // 특정 유저 장바구니 조회
    public ResponseEntity<List<CartItemResponse>> getCart(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartItems(userId));
    }

    @DeleteMapping("/item/{cartItemId}")
    public ResponseEntity<String> removeCartItem(@PathVariable Long cartItemId) {
        cartService.removeCartItem(cartItemId);
        return ResponseEntity.ok("장바구니에서 삭제되었습니다.");
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<String> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok("장바구니가 비워졌습니다.");
    }
}
