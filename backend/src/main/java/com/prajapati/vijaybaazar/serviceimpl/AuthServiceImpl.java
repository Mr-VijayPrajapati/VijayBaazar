package com.prajapati.vijaybaazar.serviceimpl;

import com.prajapati.vijaybaazar.service.AuthService;
import com.prajapati.vijaybaazar.dto.*;
import com.prajapati.vijaybaazar.entity.*;
import com.prajapati.vijaybaazar.repository.*;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDateTime;
import java.util.Random;

import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.MimeMessageHelper;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final EmailOtpRepository otpRepository;
    private final org.springframework.mail.javamail.JavaMailSender mailSender;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private String generateOtp() {
        return String.valueOf(new Random().nextInt(900000) + 100000);
    }

    @Override
    public String requestOtp(SignupRequest request) {

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return "Email already registered";
        }

        String otp = generateOtp();

        EmailOtp otpEntity = otpRepository.findByEmail(request.getEmail())
                .orElse(EmailOtp.builder().email(request.getEmail()).build());

        otpEntity.setOtp(otp);
        otpEntity.setExpiry(LocalDateTime.now().plusMinutes(5));
        otpRepository.save(otpEntity);

        // ======= SEND OTP EMAIL (Professional Company-Style) =======
     try {
    MimeMessage message = mailSender.createMimeMessage();

    MimeMessageHelper helper =
            new MimeMessageHelper(
                message,
                MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                "UTF-8"
            );

    String plainText = "Hello,\n\n"
            + "Your VijayBaazar verification code is:\n\n"
            + "OTP: " + otp + "\n\n"
            + "This one-time password is valid for the next 5 minutes.\n\n"
            + "For your security:\n"
            + "• Do NOT share this OTP with anyone.\n"
            + "• VijayBaazar will never ask for OTP.\n"
            + "• If you did not request this, ignore this email.\n\n"
            + "Thank you,\nVijayBaazar Support";

    String html = """
            <div style="font-family:Inter,Segoe UI,Arial,sans-serif;">
              <div style="max-width:600px;margin:0 auto;padding:20px;border-radius:8px;
                          border:1px solid #e8e8e8;background:#ffffff;">
                  <h2 style="color:#2874f0;text-align:center;margin-bottom:8px;">VijayBaazar</h2>
                  <p style="text-align:center;color:#666;margin-top:0;">Secure Verification Code</p>

                  <div style="background:#f4f8ff;padding:20px;border-radius:8px;text-align:center;
                              border:1px solid #dce7ff;">
                      <p style="font-size:16px;margin:0 0 8px 0;color:#333;">Your one-time password (OTP)</p>
                      <div style="font-size:32px;font-weight:bold;letter-spacing:4px;color:#000;">
                          """ + otp + """
                      </div>
                      <p style="font-size:14px;color:#555;margin-top:10px;">
                          This code is valid for the next <strong>5 minutes</strong>.
                      </p>
                  </div>

                  <div style="margin-top:20px;color:#444;font-size:14px;line-height:1.6;">
                      <strong>Security Note:</strong><br>
                      • Do NOT share this OTP with anyone.<br>
                      • VijayBaazar will never ask you for OTP.<br>
                      • If you did not request this code, ignore it.
                  </div>

                  <hr style="margin:20px 0;border:none;border-top:1px solid #eee;" />

                  <p style="font-size:13px;color:#777;text-align:center;margin:0;">
                      Need help? Contact us at support@vijaybaazar.com<br>
                      © 2025 VijayBaazar — All Rights Reserved
                  </p>
              </div>
            </div>
            """;

    helper.setTo(request.getEmail());
    helper.setSubject("Your VijayBaazar OTP");
    helper.setText(plainText, html);

    mailSender.send(message);

} catch (Exception ex) {
    System.out.println("Mail failed: " + ex.getMessage());
}

        return "OTP sent";
    }

    @Override
    public AuthResponse verifyOtp(VerifyOtpRequest request) {

        EmailOtp entity = otpRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("OTP not requested"));

        if (!entity.getOtp().equals(request.getOtp())) {
            throw new RuntimeException("Invalid OTP");
        }

        if (entity.getExpiry().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("OTP expired");
        }

        User user = User.builder()
                .name(request.getName() == null ? "User" : request.getName())
                .email(request.getEmail())
                .password(encoder.encode(request.getPassword()))
                .verified(true)
                .build();

        userRepository.save(user);
        otpRepository.delete(entity);

        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .token("token-" + user.getId())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isVerified()) {
            throw new RuntimeException("Email not verified");
        }

        if (!encoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return AuthResponse.builder()
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .token("token-" + user.getId())
                .build();
    }
}
