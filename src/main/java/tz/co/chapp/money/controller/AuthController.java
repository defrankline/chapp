package tz.co.chapp.money.controller;


import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.co.chapp.money.dto.*;
import tz.co.chapp.money.entity.User;
import tz.co.chapp.money.repository.UserRepository;
import tz.co.chapp.money.service.AuditLogService;
import tz.co.chapp.money.service.AuthService;
import tz.co.chapp.money.service.OtpService;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    @PostMapping("/request-otp")
    public ResponseEntity<String> requestOtp(@Valid @RequestBody OtpRequest request,HttpServletRequest httpRequest) {
        String ipAddress = httpRequest.getHeader("X-Forwarded-For");
        if (ipAddress == null) ipAddress = httpRequest.getRemoteAddr();
        String userAgent = httpRequest.getHeader("User-Agent");
        auditLogService.log(request.getPhone(), "OTP_REQUEST", "User requested OTP", ipAddress, userAgent);
        authService.requestOtp(request);
        return ResponseEntity.ok("OTP sent to phone");
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(HttpServletRequest req, @RequestBody @Valid OtpVerifyRequest request) {
        String ip = req.getRemoteAddr();
        boolean verified = authService.verifyOtp(request, ip);
        return verified ? ResponseEntity.ok("OTP verified") : ResponseEntity.badRequest().body("Invalid OTP");
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/request-pin-reset")
    public ResponseEntity<String> requestPinReset(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        userRepo.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));
        otpService.sendOtp(phone);
        return ResponseEntity.ok("✅ OTP sent to phone");
    }

    @PostMapping("/reset-pin")
    public ResponseEntity<String> resetPin(@RequestBody Map<String, String> body, HttpServletRequest request) {
        String phone = body.get("phone");
        String otp = body.get("otp");
        String newPin = body.get("newPin");
        String ip = request.getRemoteAddr();

        if (!otpService.verifyOtp(phone, otp, ip)) {
            return ResponseEntity.badRequest().body("❌ Invalid or expired OTP");
        }

        User user = userRepo.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPin));
        userRepo.save(user);

        return ResponseEntity.ok("✅ PIN reset successful");
    }

}

