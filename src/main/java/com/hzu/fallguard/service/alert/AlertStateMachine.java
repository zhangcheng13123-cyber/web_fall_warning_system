package com.hzu.fallguard.service.alert;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * 预警状态机：约束预警记录在 PENDING / CONFIRMED / REJECTED / ESCALATED 之间的合法流转。
 */
@Component
public class AlertStateMachine {

    public static final String PENDING = "PENDING";
    public static final String CONFIRMED = "CONFIRMED";
    public static final String REJECTED = "REJECTED";
    public static final String ESCALATED = "ESCALATED";

    public static final String ACTION_CONFIRM = "confirm";
    public static final String ACTION_REJECT = "reject";
    public static final String ACTION_ESCALATE = "escalate";

    private static final Map<String, Set<String>> TRANSITIONS = Map.of(
            PENDING, Set.of(CONFIRMED, REJECTED, ESCALATED),
            CONFIRMED, Set.of(ESCALATED),
            REJECTED, Set.of(),
            ESCALATED, Set.of()
    );

    public boolean canTransfer(String from, String to) {
        Set<String> allowed = TRANSITIONS.get(from);
        return allowed != null && allowed.contains(to);
    }

    public String resolveTarget(String action) {
        return switch (action == null ? "" : action.toLowerCase()) {
            case ACTION_CONFIRM -> CONFIRMED;
            case ACTION_REJECT -> REJECTED;
            case ACTION_ESCALATE -> ESCALATED;
            default -> throw new IllegalArgumentException("不支持的处置动作: " + action);
        };
    }

    public void assertTransfer(String from, String to) {
        if (!canTransfer(from, to)) {
            throw new IllegalStateException("预警状态不允许从 " + from + " 流转为 " + to);
        }
    }
}
