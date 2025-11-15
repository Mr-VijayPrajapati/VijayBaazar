
package com.prajapati.vijaybaazar.controller;

import com.prajapati.vijaybaazar.dto.CartItemDTO;
import com.prajapati.vijaybaazar.dto.CartResponseDTO;
import com.prajapati.vijaybaazar.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<CartItemDTO> addToCart(@RequestParam Long userId, @RequestParam Long productId, @RequestParam Integer quantity){ return ResponseEntity.ok(cartService.addToCart(userId, productId, quantity)); }

    @PutMapping("/update")
    public ResponseEntity<CartItemDTO> updateQty(@RequestParam Long userId, @RequestParam Long productId, @RequestParam Integer quantity){ return ResponseEntity.ok(cartService.updateQuantity(userId, productId, quantity)); }

    @DeleteMapping("/remove")
    public ResponseEntity<String> remove(@RequestParam Long userId, @RequestParam Long productId){ cartService.removeFromCart(userId, productId); return ResponseEntity.ok("removed"); }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clear(@RequestParam Long userId){ cartService.clearCart(userId); return ResponseEntity.ok("cleared"); }

    @GetMapping
    public ResponseEntity<CartResponseDTO> getCart(@RequestParam Long userId){ return ResponseEntity.ok(cartService.getCart(userId)); }
}
