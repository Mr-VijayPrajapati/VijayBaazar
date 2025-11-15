package com.prajapati.vijaybaazar.serviceimpl;

import com.prajapati.vijaybaazar.service.CartService;
import com.prajapati.vijaybaazar.dto.*;
import com.prajapati.vijaybaazar.entity.*;
import com.prajapati.vijaybaazar.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    private double safeDouble(Double v) {
        return v == null ? 0.0 : v;
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart c = new Cart();
                    c.setUserId(userId);
                    return cartRepository.save(c);
                });
    }

    // ---------------------------------------------------------
    // ADD TO CART
    // ---------------------------------------------------------
    @Override
    @Transactional
    public CartItemDTO addToCart(Long userId, Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0)
            throw new RuntimeException("Invalid quantity");

        var cart = getOrCreateCart(userId);

        var product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        var item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseGet(() -> {
                    CartItem ci = CartItem.builder()
                            .product(product)
                            .quantity(0)
                            .cart(cart)
                            .build();
                    cart.getItems().add(ci);
                    return ci;
                });

        item.setQuantity(item.getQuantity() + quantity);

        cartRepository.save(cart);

        return CartItemDTO.builder()
                .productId(product.getId())
                .productName(product.getName())
                .price(safeDouble(product.getPrice()))
                .quantity(item.getQuantity())
                .totalPrice(safeDouble(product.getPrice()) * item.getQuantity())
                .build();
    }


    // ---------------------------------------------------------
    // UPDATE QUANTITY
    // ---------------------------------------------------------
    @Override
    @Transactional
    public CartItemDTO updateQuantity(Long userId, Long productId, Integer quantity) {

        if (quantity == null || quantity <= 0)
            throw new RuntimeException("Quantity must be > 0");

        var cart = getOrCreateCart(userId);

        var product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        var item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseGet(() -> {
                    CartItem ci = CartItem.builder()
                            .product(product)
                            .quantity(0)
                            .cart(cart)
                            .build();
                    cart.getItems().add(ci);
                    return ci;
                });

        item.setQuantity(quantity);
        cartRepository.save(cart);

        return CartItemDTO.builder()
                .productId(product.getId())
                .productName(product.getName())
                .price(safeDouble(product.getPrice()))
                .quantity(item.getQuantity())
                .totalPrice(safeDouble(product.getPrice()) * item.getQuantity())
                .build();
    }


    // ---------------------------------------------------------
    // REMOVE ITEM
    // ---------------------------------------------------------
    @Override
    @Transactional
    public void removeFromCart(Long userId, Long productId) {
        var cart = getOrCreateCart(userId);

        cart.getItems().removeIf(i -> i.getProduct().getId().equals(productId));

        cartRepository.save(cart);
    }


    // ---------------------------------------------------------
    // CLEAR CART
    // ---------------------------------------------------------
    @Override
    @Transactional
    public void clearCart(Long userId) {
        var cart = getOrCreateCart(userId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }


    // ---------------------------------------------------------
    // GET CART
    // ---------------------------------------------------------
    @Override
    public CartResponseDTO getCart(Long userId) {

        var cart = getOrCreateCart(userId);

        var items = cart.getItems().stream()
                .map(i -> CartItemDTO.builder()
                        .productId(i.getProduct().getId())
                        .productName(i.getProduct().getName())
                        .price(safeDouble(i.getProduct().getPrice()))
                        .quantity(i.getQuantity())
                        .totalPrice(safeDouble(i.getProduct().getPrice()) * i.getQuantity())
                        .build())
                .collect(Collectors.toList());

        double total = items.stream().mapToDouble(CartItemDTO::getTotalPrice).sum();

        return CartResponseDTO.builder()
                .items(items)
                .grandTotal(total)
                .build();
    }
}
