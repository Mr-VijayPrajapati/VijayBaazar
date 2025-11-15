
package com.prajapati.vijaybaazar.dto;

import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor
public class VerifyOtpRequest { private String email; private String otp; private String name; private String password; }
