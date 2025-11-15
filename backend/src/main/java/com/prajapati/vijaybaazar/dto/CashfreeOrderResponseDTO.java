
package com.prajapati.vijaybaazar.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CashfreeOrderResponseDTO {
    private Long orderId; private Long userId; private String status; private String cfOrderId; private String paymentSessionId; private Double grandTotal; private String paymentLink;
}
