package com.hzu.fallguard.service.replay;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 回放调度器：按会话倍速周期性推进回放游标，注入事件直至会话结束。
 */
@Component
public class ReplayScheduler implements DisposableBean {

    private static final Logger log = LoggerFactory.getLogger(ReplayScheduler.class);

    private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(2);
    private final Map<Long, ScheduledFuture<?>> tasks = new ConcurrentHashMap<>();

    @Autowired
    private ReplayService replayService;

    public void start(Long sessionId, int speed) {
        stop(sessionId);
        long interval = Math.max(1, 60 / Math.max(1, speed));
        ScheduledFuture<?> future = executor.scheduleWithFixedDelay(() -> {
            try {
                if (!replayService.step(sessionId)) {
                    stop(sessionId);
                }
            } catch (Exception e) {
                log.warn("回放推进失败 sessionId={}: {}", sessionId, e.getMessage());
                stop(sessionId);
            }
        }, interval, interval, TimeUnit.SECONDS);
        tasks.put(sessionId, future);
    }

    public void stop(Long sessionId) {
        ScheduledFuture<?> future = tasks.remove(sessionId);
        if (future != null) {
            future.cancel(false);
        }
    }

    public boolean isRunning(Long sessionId) {
        ScheduledFuture<?> future = tasks.get(sessionId);
        return future != null && !future.isCancelled() && !future.isDone();
    }

    @Override
    public void destroy() {
        executor.shutdownNow();
    }
}
