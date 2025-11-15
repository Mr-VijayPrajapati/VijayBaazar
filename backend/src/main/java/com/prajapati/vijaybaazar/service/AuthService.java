
package com.prajapati.vijaybaazar.service;

import com.prajapati.vijaybaazar.dto.*;

public interface AuthService {
    String requestOtp(SignupRequest request);
    AuthResponse verifyOtp(VerifyOtpRequest request);
    AuthResponse login(LoginRequest request);
}
