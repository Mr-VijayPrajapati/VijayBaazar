package com.prajapati.vijaybaazar.controller;

import com.prajapati.vijaybaazar.dto.CashfreeOrderResponseDTO;
import com.prajapati.vijaybaazar.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<?> createOrder(@RequestBody Map<String,Object> payload){
        try {

            if(payload.get("orderId") == null)
                return ResponseEntity.badRequest().body(Map.of("error","orderId missing"));

            if(payload.get("amount") == null)
                return ResponseEntity.badRequest().body(Map.of("error","amount missing"));

            String customerPhone = String.valueOf(payload.get("customerPhone")).trim();
            if (customerPhone.equals("") || customerPhone.equals("null")) {
                return ResponseEntity.badRequest().body(Map.of("error","Customer phone is required"));
            }

            Long orderId = Long.valueOf(payload.get("orderId").toString());
            Double amount = Double.valueOf(payload.get("amount").toString());
            String customerName = String.valueOf(payload.get("customerName"));
            String customerEmail = String.valueOf(payload.get("customerEmail"));

            CashfreeOrderResponseDTO dto =
                    paymentService.createCashfreeOrder(orderId, amount, customerName, customerEmail, customerPhone);

            return ResponseEntity.ok(dto);

        } catch(Exception e){
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/webhook")
    public ResponseEntity<?> webhook(@RequestBody String payload){
        paymentService.handleWebhook(payload, null);
        return ResponseEntity.ok(Map.of("status","ok"));
    }
}
