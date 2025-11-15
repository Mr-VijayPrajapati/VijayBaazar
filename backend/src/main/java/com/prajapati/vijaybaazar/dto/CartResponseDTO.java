
package com.prajapati.vijaybaazar.dto;

import lombok.*;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CartResponseDTO { private List<CartItemDTO> items; private Double grandTotal; }
