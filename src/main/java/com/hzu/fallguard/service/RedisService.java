package com.hzu.fallguard.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

/**
 * Redis 缓存服务：设备在线状态、图形验证码、回放去重标识等键值操作。
 */
@Service
public class RedisService {

    public static final String KEY_CAPTCHA = "captcha:";
    public static final String KEY_DEVICE_ONLINE = "device:online:";
    public static final String KEY_REPLAY_DEDUP = "replay:dedup:";

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void set(String key, String value, Duration ttl) {
        stringRedisTemplate.opsForValue().set(key, value, ttl);
    }

    public void set(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }

    public long increment(String key) {
        Long value = stringRedisTemplate.opsForValue().increment(key);
        return value == null ? 0L : value;
    }

    public void expire(String key, Duration ttl) {
        stringRedisTemplate.expire(key, ttl);
    }

    public Set<String> keys(String pattern) {
        return stringRedisTemplate.keys(pattern);
    }

    /**
     * 标记回放录音已处理，返回 true 表示首次出现（未重复）。
     */
    public boolean markReplayRecord(String sessionKey, String recordingId, Duration ttl) {
        String key = KEY_REPLAY_DEDUP + sessionKey + ":" + recordingId;
        Boolean absent = stringRedisTemplate.opsForValue().setIfAbsent(key, "1", ttl);
        return Boolean.TRUE.equals(absent);
    }

    public boolean verifyCaptcha(String captchaKey, String captcha) {
        if (StringUtils.isBlank(captchaKey) || StringUtils.isBlank(captcha)) {
            return false;
        }
        String cached = get(KEY_CAPTCHA + captchaKey);
        if (cached == null) {
            return false;
        }
        delete(KEY_CAPTCHA + captchaKey);
        return cached.equalsIgnoreCase(captcha.trim());
    }
}
