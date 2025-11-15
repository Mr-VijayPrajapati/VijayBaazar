
package com.prajapati.vijaybaazar.service;

import com.prajapati.vijaybaazar.dto.CartItemDTO;
import com.prajapati.vijaybaazar.dto.CartResponseDTO;
import java.util.List;

public interface CartService {
    CartItemDTO addToCart(Long userId, Long productId, Integer quantity);
    CartItemDTO updateQuantity(Long userId, Long productId, Integer quantity);
    void removeFromCart(Long userId, Long productId);
    void clearCart(Long userId);
    CartResponseDTO getCart(Long userId);
}
