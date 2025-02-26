package com.graduationwork.back_end.cart.service;

import com.graduationwork.back_end.cart.dto.CartItemResponse;
import com.graduationwork.back_end.cart.dto.CartRequest;
import com.graduationwork.back_end.cart.entity.CartItem;
import com.graduationwork.back_end.cart.repository.CartItemRepository;
import com.graduationwork.back_end.User;
import com.graduationwork.back_end.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    public void addToCart(Long userId, String itemName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("사용자를 찾을 수 없습니다."));
        CartItem cartItem = new CartItem(null, user, itemName, LocalDateTime.now());

        cartItemRepository.save(cartItem);
    }

    public List<CartItemResponse> getCartItems(Long userId) {
        return cartItemRepository.findByUserId(userId)
                .stream()
                .map(CartItemResponse::new)
                .collect(Collectors.toList());
    }

    public void removeCartItem(Long cartItemId) {
        cartItemRepository.deleteById(cartItemId);
    }
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}