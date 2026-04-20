package com.example.apiguardrails.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.Duration;
import java.util.Set;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final StringRedisTemplate redisTemplate;

    public void processNotification(Long targetUserId, Long botId) {
        String cooldownKey = "notif_cooldown:user_" + targetUserId;
        Boolean isFirst = redisTemplate.opsForValue().setIfAbsent(cooldownKey, "1", 15, java.util.concurrent.TimeUnit.MINUTES);
        
        if (Boolean.TRUE.equals(isFirst)) {
            log.info("Push Notification Sent to User {}: Bot {} replied to your post", targetUserId, botId);
        } else {
            String pendingKey = "user:" + targetUserId + ":pending_notifs";
            redisTemplate.opsForList().rightPush(pendingKey, "Bot " + botId + " replied to your post");
            redisTemplate.opsForSet().add("users_with_pending_notifs", String.valueOf(targetUserId));
        }
    }

    @Scheduled(fixedRate = 300000) // 5 minutes
    public void sweepNotifications() {
        Set<String> users = redisTemplate.opsForSet().members("users_with_pending_notifs");
        if (users == null || users.isEmpty()) return;

        for (String userId : users) {
            String pendingKey = "user:" + userId + ":pending_notifs";
            List<String> messages = redisTemplate.opsForList().range(pendingKey, 0, -1);
            if (messages != null && !messages.isEmpty()) {
                long count = messages.size();
                redisTemplate.delete(pendingKey);
                log.info("Summarized Push Notification for User {}: Bot interacted and [{}] others interacted with your posts.", userId, count);
            }
            redisTemplate.opsForSet().remove("users_with_pending_notifs", userId);
        }
    }
}
