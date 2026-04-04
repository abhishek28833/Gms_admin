package com.admin.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisStartupVerifier {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisConnectionFactory redisConnectionFactory;

    @EventListener(ApplicationReadyEvent.class)
    public void verifyRedisConnection() {
        try {
            String pong = redisConnectionFactory
                    .getConnection()
                    .ping();

            if ("PONG".equalsIgnoreCase(pong)) {
                log.info(" Redis connected successfully at startup — PONG received");
            }

            redisTemplate.opsForValue().set("startup:check", "ok");
            Object val = redisTemplate.opsForValue().get("startup:check");
            redisTemplate.delete("startup:check");

            log.info(" Redis read/write verified successfully");

        } catch (Exception e) {
            //  Print full stack trace
            log.error(" Redis connection FAILED at startup: {}", e.getMessage());
            log.error(" Full error: ", e);  // ← add this line
            Throwable cause = e.getCause();
            while (cause != null) {
                log.error(" Caused by: {}", cause.getMessage());
                cause = cause.getCause();
            }
        }
    }
}