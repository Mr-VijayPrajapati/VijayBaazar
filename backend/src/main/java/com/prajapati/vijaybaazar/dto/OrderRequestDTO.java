
package com.prajapati.vijaybaazar.dto;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderRequestDTO {
    private Long userId; private String customerName; private String customerEmail; private String customerPhone; private String shippingAddress; private Double totalAmount;
    private List<CartItemDTO> items;
}
