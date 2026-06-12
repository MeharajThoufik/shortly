package com.shotly.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
public class RateLimiterService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final int MAX_REQUESTS = 5; // 5 per minute
    private static final int WINDOW_SECONDS = 60;

    public RateLimiterService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isAllowed(String userId) {
        // Current window — truncate to minute
        long windowStart = System.currentTimeMillis() / 1000 / WINDOW_SECONDS;
        String key = "rate:" + userId + ":" + windowStart;

        // Atomic increment
        Long count = redisTemplate.opsForValue().increment(key);

        // Set TTL on first request in window
        if (count == 1) {
            redisTemplate.expire(key, Duration.ofSeconds(WINDOW_SECONDS));
        }

        log.info("Rate check. userId={}, count={}, limit={}",
                userId, count, MAX_REQUESTS);

        return count <= MAX_REQUESTS;
    }

    // ---Lua Script for production ready---
//    private static final String RATE_LIMIT_SCRIPT =
//            "local count = redis.call('INCR', KEYS[1]) " +
//                    "if count == 1 then " +
//                    "    redis.call('EXPIRE', KEYS[1], ARGV[1]) " +
//                    "end " +
//                    "return count";
//
//    public boolean isAllowed(String email) {
//        long windowStart = System.currentTimeMillis() / 1000 / WINDOW_SECONDS;
//        String key = "rate:" + email + ":" + windowStart;
//
//        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
//        script.setScriptText(RATE_LIMIT_SCRIPT);
//        script.setResultType(Long.class);
//
//        Long count = redisTemplate.execute(
//                script,
//                List.of(key),
//                String.valueOf(WINDOW_SECONDS)
//        );
//
//        log.info("Rate check. email={}, count={}, limit={}", email, count, MAX_REQUESTS);
//        return count <= MAX_REQUESTS;
//    }
}