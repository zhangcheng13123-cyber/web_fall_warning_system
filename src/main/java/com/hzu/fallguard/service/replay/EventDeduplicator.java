package com.hzu.fallguard.service.replay;

import com.hzu.fallguard.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 事件去重器：回放过程中按录音标识在 Redis 中做幂等控制，避免重复注入事件。
 */
@Component
public class EventDeduplicator {

    private static final Duration DEDUP_TTL = Duration.ofHours(6);

    @Autowired
    private RedisService redisService;

    /**
     * 标记录音已处理，返回 true 表示首次出现。
     */
    public boolean acquire(String sessionKey, String recordingId) {
        return redisService.markReplayRecord(sessionKey, recordingId, DEDUP_TTL);
    }

    public void release(String sessionKey, String recordingId) {
        redisService.delete(RedisService.KEY_REPLAY_DEDUP + sessionKey + ":" + recordingId);
    }
}
