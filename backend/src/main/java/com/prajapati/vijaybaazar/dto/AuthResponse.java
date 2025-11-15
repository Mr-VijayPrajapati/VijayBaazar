
package com.prajapati.vijaybaazar.dto;

import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private Long userId; private String name; private String email; private String token;
}
