package com.sms.sms_sender.repository;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BlocklistRepository {

    private static final String BLOCKLIST_KEY = "sms:blocklist";

    private final StringRedisTemplate redisTemplate;

    public BlocklistRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isBlocked(String phoneNumber) {
        return Boolean.TRUE.equals(redisTemplate.opsForSet().isMember(BLOCKLIST_KEY, phoneNumber));
    }

    public void addToBlocklist(String phoneNumber) {
        redisTemplate.opsForSet().add(BLOCKLIST_KEY, phoneNumber);
    }

    public void removeFromBlocklist(String phoneNumber) {
        redisTemplate.opsForSet().remove(BLOCKLIST_KEY, phoneNumber);
    }
}
