package com.example.apiguardrails.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import com.example.apiguardrails.entity.AuthorType;

@Service
@RequiredArgsConstructor
public class ViralityService {
    
    private final StringRedisTemplate redisTemplate;

    public void incrementScore(Long postId, AuthorType authorType, String interactionType) {
        String key = "post:" + postId + ":virality_score";
        long delta = 0;
        if (authorType == AuthorType.BOT && "COMMENT".equals(interactionType)) {
            delta = 1;
        } else if (authorType == AuthorType.USER && "LIKE".equals(interactionType)) {
            delta = 20;
        } else if (authorType == AuthorType.USER && "COMMENT".equals(interactionType)) {
            delta = 50;
        }
        
        if (delta > 0) {
            redisTemplate.opsForValue().increment(key, delta);
        }
    }
}
