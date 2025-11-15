
package com.prajapati.vijaybaazar.service;

import com.prajapati.vijaybaazar.dto.OrderResponseDTO;
import com.prajapati.vijaybaazar.dto.OrderRequestDTO;
import java.util.List;

public interface OrderService {
    OrderResponseDTO placeOrder(OrderRequestDTO request);
    OrderResponseDTO placeOrder(Long userId);
    OrderResponseDTO getOrder(Long id);
    List<OrderResponseDTO> getOrdersByUser(Long userId);
    OrderResponseDTO updateOrderStatus(Long id, String status);
}
