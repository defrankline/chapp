package tz.co.chapp.money.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final RedisTemplate<String, String> redisTemplate;
    private final NotificationService notificationService;
    private final OtpAuditService auditService;


    private static final Duration OTP_EXPIRY = Duration.ofMinutes(5);
    private static final Duration RATE_LIMIT_WINDOW = Duration.ofHours(1);
    private static final int MAX_REQUESTS = 5;

    public void sendOtp(String phone) {

        if (auditService.isLocked(phone)) {
            auditService.logAttempt(phone, "SYSTEM", false, "Temporarily locked due to repeated failures");
            throw new RuntimeException("Too many failed attempts. Try again later.");
        }

        String countKey = "otp:count:" + phone;
        String otpKey = "otp:code:" + phone;

        // Check rate limit
        String countStr = redisTemplate.opsForValue().get(countKey);
        int count = countStr == null ? 0 : Integer.parseInt(countStr);
        if (count >= MAX_REQUESTS) {
            throw new RuntimeException("Too many OTP requests. Please try again later.");
        }

        // Generate OTP
        String otp = String.valueOf(100_000 + new Random().nextInt(900_000));

        // Save OTP with TTL
        redisTemplate.opsForValue().set(otpKey, otp, OTP_EXPIRY);
        redisTemplate.opsForValue().increment(countKey);
        redisTemplate.expire(countKey, RATE_LIMIT_WINDOW);

        // Send via SMS
        notificationService.sendSms(phone, "Your CHAPP verification code is: " + otp);
    }

    public boolean verifyOtp(String phone, String code, String ip) {
        String otpKey = "otp:code:" + phone;
        String realCode = redisTemplate.opsForValue().get(otpKey);

        boolean success = realCode != null && realCode.equals(code);
        auditService.logAttempt(phone, ip, success, success ? "Verified" : "Invalid code");

        if (!success) return false;

        redisTemplate.delete(otpKey);
        return true;
    }

}

