package com.prajapati.vijaybaazar.controller;

import com.prajapati.vijaybaazar.dto.OrderRequestDTO;
import com.prajapati.vijaybaazar.dto.OrderResponseDTO;
import com.prajapati.vijaybaazar.service.OrderService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * Place order (two ways):
     * 1️⃣ FE sends full JSON -> orderService.placeOrder(req)
     * 2️⃣ FE sends only ?userId=1 -> orderService.placeOrder(userId)
     */
    @PostMapping
    public ResponseEntity<OrderResponseDTO> place(
            @RequestParam(required = false) Long userId,
            @RequestBody(required = false) OrderRequestDTO req
    ) {

        // Case 1 → Full order request (correct FE checkout flow)
        if (req != null) {
            return ResponseEntity.ok(orderService.placeOrder(req));
        }

        // Case 2 → Only userId (auto-create order from cart)
        if (userId != null) {
            return ResponseEntity.ok(orderService.placeOrder(userId));
        }

        // Error
        return ResponseEntity.badRequest().body(null);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrder(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<OrderResponseDTO>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponseDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }
}
