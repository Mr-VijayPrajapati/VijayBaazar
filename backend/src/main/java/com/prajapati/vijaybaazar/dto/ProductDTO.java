
package com.prajapati.vijaybaazar.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductDTO {
    private Long id; private String name; private String description; private Double price; private Integer stockQuantity; private String category; private String imageUrl;
}
