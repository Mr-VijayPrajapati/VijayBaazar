
package com.prajapati.vijaybaazar.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CartItemDTO { private Long productId; private String productName; private Double price; private Integer quantity; private Double totalPrice; }
