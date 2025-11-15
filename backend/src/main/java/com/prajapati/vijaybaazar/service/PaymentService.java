
package com.prajapati.vijaybaazar.service;

import com.prajapati.vijaybaazar.dto.CashfreeOrderResponseDTO;
import com.prajapati.vijaybaazar.entity.Order;

public interface PaymentService {
    CashfreeOrderResponseDTO createCashfreeOrder(Long orderId);
    CashfreeOrderResponseDTO createCashfreeOrder(Long orderId, Double amount, String customerName, String customerEmail, String customerPhone);
    void handleWebhook(String payload, String signatureHeader);
    Order getOrder(Long orderId);
}
