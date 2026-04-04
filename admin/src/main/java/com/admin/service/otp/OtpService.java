package com.admin.service.otp;

import com.admin.model.dto.OtpCache;
import com.admin.utils.OtpGenerator;
import com.admin.utils.RedisKeys;
import com.admin.utils.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpService {

    private final RedisService redisService;
    private final OtpGenerator otpGenerator;
    private final EmailService emailService;
    private final SmsService smsService;

    public void sendEmailOtp(String email) {

        log.info("[OTP] Generating email OTP for: {}", email);

        String otp = otpGenerator.generate();

        // Save OTP to Redis with 5 min TTL
        redisService.set(
                RedisKeys.emailOtp(email),
                OtpCache.builder()
                        .otp(otp)
                        .attempts(0)
                        .build(),
                5
        );

        // Send via Brevo
        emailService.sendOtpEmail(email, otp);

        log.info("[OTP] Email OTP sent successfully to: {}, OTP: {}", email, otp);
    }

    public void sendPhoneOtp(String phone) {
        String otp = otpGenerator.generate();

        redisService.set(
                RedisKeys.phoneOtp(phone),
                OtpCache.builder()
                        .otp(otp)
                        .attempts(0)
                        .build(),
                5
        );

        smsService.sendOtpSms(phone, otp);
        log.info("[OTP] Phone OTP sent successfully to: {}, OTP: {}", phone,otp);
    }
}