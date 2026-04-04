package com.admin.service.otp;

import com.admin.exceptions.GmsExceptionHandler;
import com.admin.model.dto.OtpCache;
import com.admin.model.dto.SignupCache;
import com.admin.model.dto.VerifyOtpRequest;
import com.admin.service.keycloak.KeycloakUserServiceInterface;
import com.admin.utils.RedisKeys;
import com.admin.utils.RedisService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OtpVerificationService {

    private final RedisService redisService;
    public final KeycloakUserServiceInterface keycloakUserServiceInterface;

    public void verifyOtps(VerifyOtpRequest request) {

        // 1. Load signup cache
        SignupCache cache = redisService.get(
                RedisKeys.signup(request.getEmail()), SignupCache.class);

        if (cache == null) {
            throw new GmsExceptionHandler("GMS-109"); // session expired
        }

        // 2. Verify OTPs
        if (!cache.isEmailVerified()) {
            verifyEmailOtp(request.getEmail(), request.getEmailOtp(), cache);
        }

        if (!cache.isPhoneVerified()) {
            verifyPhoneOtp(request.getPhone(), request.getPhoneOtp(), cache);
        }

        // 3. Check both verified
        if (!cache.isEmailVerified() || !cache.isPhoneVerified()) {
            throw new GmsExceptionHandler("GMS-110");
        }

        // 4. Create user in Keycloak + assign role
        try {
            keycloakUserServiceInterface.registerUser(cache.getSignupData(), "USER");
        } catch (Exception e) {
            log.error("User registration failed: {}", e.getMessage());
            throw new GmsExceptionHandler("GMS-501"); // user creation failed
        }

        redisService.delete(RedisKeys.signup(request.getEmail()));     // signup cache
        redisService.delete(RedisKeys.emailOtp(request.getEmail()));   // email OTP
        redisService.delete(RedisKeys.phoneOtp(request.getPhone()));   // phone OTP
    }

    private void verifyEmailOtp(String email, String otp, SignupCache cache) {
        OtpCache stored = redisService.get(RedisKeys.emailOtp(email), OtpCache.class);

        if (stored == null || !stored.getOtp().equals(otp))
            throw new RuntimeException("Invalid Email OTP");

        cache.setEmailVerified(true);
        redisService.delete(RedisKeys.emailOtp(email));
    }

    private void verifyPhoneOtp(String phone, String otp, SignupCache cache) {
        OtpCache stored = redisService.get(RedisKeys.phoneOtp(phone), OtpCache.class);

        if (stored == null || !stored.getOtp().equals(otp))
            throw new RuntimeException("Invalid Phone OTP");

        cache.setPhoneVerified(true);
        redisService.delete(RedisKeys.phoneOtp(phone));
    }
}
