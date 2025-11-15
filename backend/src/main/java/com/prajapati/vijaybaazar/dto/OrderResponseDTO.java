
package com.prajapati.vijaybaazar.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderResponseDTO {
    private Long orderId; private Long userId; private String status; private LocalDateTime createdAt;
    private List<CartItemDTO> items; private Double grandTotal; private String paymentLink;
}
