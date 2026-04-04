package com.admin.service.otp;
import com.admin.exceptions.GmsExceptionHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsService {

    private final RestTemplate restTemplate;

    @Value("${fast2sms.api-key}")
    private String apiKey;

    @Value("${fast2sms.sender-id}")
    private String senderId;

    @Value("${fast2sms.message}")
    private String messageTemplate;

    @Value("${fast2sms.otp-expiry-minutes}")
    private int otpExpiryMinutes;

    @Value("${other.sms-mock-enabled:true}")
    private boolean mockEnabled;

    private static final String FAST2SMS_URL =
            "https://www.fast2sms.com/dev/bulkV2";

    public void sendOtpSms(String phone, String otp) {

        // ✅ Mock mode — just log OTP to console
        if (mockEnabled) {
            log.info("==============================================");
            log.info("[SMS-MOCK] Phone : {}", phone);
            log.info("[SMS-MOCK] OTP   : {}", otp);
            log.info("[SMS-MOCK] Valid : {} minutes", otpExpiryMinutes);
            log.info("==============================================");
            return;
        }

        // Real SMS via Fast2SMS
        log.info("[Fast2SMS] Sending OTP SMS to: {}", phone);

        String message = messageTemplate.replace("{otp}", otp);

        String url = FAST2SMS_URL
                + "?authorization=" + apiKey
                + "&sender_id=" + senderId
                + "&message=" + encodeMessage(message)
                + "&language=english"
                + "&route=q"
                + "&numbers=" + phone;

        log.debug("[Fast2SMS] Calling API for number: {}", phone);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("authorization", apiKey);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    request,
                    String.class
            );

            log.debug("[Fast2SMS] Response status: {} body: {}",
                    response.getStatusCode(), response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("[Fast2SMS] OTP SMS sent successfully to: {}", phone);
            } else {
                log.error("[Fast2SMS] Failed — status: {} body: {}",
                        response.getStatusCode(), response.getBody());
                throw new GmsExceptionHandler("GMS-602");
            }

        } catch (GmsExceptionHandler e) {
            throw e;
        } catch (Exception e) {
            log.error("[Fast2SMS] Exception while sending SMS to: {} error: {}",
                    phone, e.getMessage());
            throw new GmsExceptionHandler("GMS-602");
        }
    }

    private String encodeMessage(String message) {
        try {
            return java.net.URLEncoder.encode(message,
                    java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("[Fast2SMS] Failed to encode message: {}", e.getMessage());
            return message;
        }
    }
}
