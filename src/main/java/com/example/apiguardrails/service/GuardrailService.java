package com.example.apiguardrails.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class GuardrailService {
    
    public static final int MAX_BOT_REPLIES = 100;
    public static final int MAX_DEPTH = 20;
    public static final int COOLDOWN_MINUTES = 10;

    private final StringRedisTemplate redisTemplate;

    public void checkHorizontalCap(Long postId) {
        String key = "post:" + postId + ":bot_count";
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count > MAX_BOT_REPLIES) {
            log.warn("Horizontal cap exceeded for post {}", postId);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Bot limit reached for post");
        }
    }

    public void checkVerticalCap(Integer parentDepthLevel) {
        if (parentDepthLevel != null && parentDepthLevel >= MAX_DEPTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Comment depth exceeds maximum of " + MAX_DEPTH);
        }
    }

    public void checkCooldownCap(Long botId, Long userId) {
        String key = "cooldown:bot_" + botId + ":human_" + userId;
        Boolean allowed = redisTemplate.opsForValue().setIfAbsent(key, "1", COOLDOWN_MINUTES, java.util.concurrent.TimeUnit.MINUTES);
        if (Boolean.FALSE.equals(allowed)) {
            log.warn("Cooldown cap triggered for bot {} on human {}", botId, userId);
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Bot is on cooldown for this human");
        }
    }
}
