package com.hzu.fallguard.service.alert;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 升级策略：定义预警超时阈值与超时后的通知对象。
 */
@Component
public class EscalationPolicy {

    @Value("${fallguard.alert.timeout-seconds:120}")
    private long timeoutSeconds;

    @Value("${fallguard.alert.escalate-to:family01}")
    private String escalateTo;

    public LocalDateTime cutoff() {
        return LocalDateTime.now().minusSeconds(timeoutSeconds);
    }

    public String escalateTo() {
        return escalateTo;
    }

    public long timeoutSeconds() {
        return timeoutSeconds;
    }
}
