package com.admin.service.otp;

import com.admin.exceptions.GmsExceptionHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import sibApi.TransactionalEmailsApi;
import sibModel.*;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final TransactionalEmailsApi emailsApi;

    @Value("${brevo.from-email}")
    private String fromEmail;

    @Value("${brevo.from-name}")
    private String fromName;

    @Value("${brevo.otp-template.subject}")
    private String otpSubject;

    @Value("${brevo.otp-template.expiry-minutes}")
    private int expiryMinutes;

    @Value("${other.email-mock-enabled:true}")
    private boolean mockEnabled;

    public void sendOtpEmail(String toEmail, String otp) {

        if (mockEnabled) {
            log.info("==============================================");
            log.info("[EMAIL-MOCK] Phone : {}", toEmail);
            log.info("[EMAIL-MOCK] OTP   : {}", otp);
            log.info("[EMAIL-MOCK] Valid : {} minutes", expiryMinutes);
            log.info("==============================================");
            return;
        }

        log.info("[Brevo] Sending OTP email to: {}", toEmail);

        try {
            SendSmtpEmail email = new SendSmtpEmail();

            // From
            SendSmtpEmailSender sender = new SendSmtpEmailSender();
            sender.setEmail(fromEmail);
            sender.setName(fromName);
            email.setSender(sender);

            // To
            SendSmtpEmailTo recipient = new SendSmtpEmailTo();
            recipient.setEmail(toEmail);
            email.setTo(List.of(recipient));

            // Subject
            email.setSubject(otpSubject);

            // HTML Body
            email.setHtmlContent(buildOtpEmailTemplate(otp));

            // Send
            CreateSmtpEmail result = emailsApi.sendTransacEmail(email);

            log.info("[Brevo] OTP email sent successfully to: {} messageId: {}",
                    toEmail, result.getMessageId());

        } catch (Exception e) {
            log.error("[Brevo] Failed to send OTP email to: {} error: {}",
                    toEmail, e.getMessage());
            throw new GmsExceptionHandler("GMS-601");
        }
    }

    private String buildOtpEmailTemplate(String otp) {
        return """
                <!DOCTYPE html>
                <html>
                <body style="font-family: Arial, sans-serif; max-width: 600px;
                             margin: 0 auto; padding: 20px;">
                
                    <div style="background-color: #f8f9fa; padding: 30px;
                                border-radius: 10px; text-align: center;">
                
                        <h2 style="color: #333333;">Verify Your Account</h2>
                
                        <p style="color: #666666; font-size: 16px;">
                            Use the OTP below to verify your email address.
                            This OTP is valid for <strong>%d minutes</strong>.
                        </p>
                
                        <div style="background-color: #ffffff; padding: 20px;
                                    border-radius: 8px; margin: 20px 0;
                                    border: 2px dashed #007bff;">
                            <h1 style="color: #007bff; font-size: 42px;
                                       letter-spacing: 10px; margin: 0;">%s</h1>
                        </div>
                
                        <p style="color: #999999; font-size: 13px;">
                            Do not share this OTP with anyone.<br/>
                            If you did not request this, please ignore this email.
                        </p>
                
                    </div>
                
                </body>
                </html>
                """.formatted(expiryMinutes, otp);
    }
}
