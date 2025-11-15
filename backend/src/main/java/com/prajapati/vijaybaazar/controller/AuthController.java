
    package com.prajapati.vijaybaazar.controller;

    import com.prajapati.vijaybaazar.dto.*;
    import com.prajapati.vijaybaazar.service.AuthService;
    import lombok.RequiredArgsConstructor;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    @RestController
    @RequestMapping("/api/auth")
    @RequiredArgsConstructor
    public class AuthController {
        private final AuthService authService;

        @PostMapping("/signup/request-otp")
        public ResponseEntity<String> requestOtp(@RequestBody SignupRequest request){ return ResponseEntity.ok(authService.requestOtp(request)); }

        @PostMapping("/signup/verify")
        public ResponseEntity<AuthResponse> verifyOtp(@RequestBody VerifyOtpRequest request){ return ResponseEntity.ok(authService.verifyOtp(request)); }

        @PostMapping("/login")
        public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request){ return ResponseEntity.ok(authService.login(request)); }
    }
