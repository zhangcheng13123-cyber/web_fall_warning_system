package com.hzu.fallguard.service;

import com.hzu.fallguard.entity.FallEvent;
import com.hzu.fallguard.mapper.FallEventMapper;
import com.hzu.fallguard.service.audit.EventTimelineService;
import com.hzu.fallguard.service.alert.AlertStateMachine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 跌倒事件服务：事件生成（入库即由触发器生成预警）、查询与处置流转。
 */
@Service
public class FallEventService {

    private static final DateTimeFormatter EVENT_NO_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final AtomicInteger SEQUENCE = new AtomicInteger(0);

    @Autowired
    private FallEventMapper fallEventMapper;

    @Autowired
    private EventTimelineService timelineService;

    public List<FallEvent> findList(String eventNo, String elderName, String status,
                                    LocalDateTime startTime, LocalDateTime endTime) {
        return fallEventMapper.findList(eventNo, elderName, status, startTime, endTime);
    }

    public FallEvent findById(Long id) {
        return fallEventMapper.findById(id);
    }

    public List<FallEvent> findRecent(int limit) {
        return fallEventMapper.findRecent(limit);
    }

    public int countByStatus(String status) {
        return fallEventMapper.countByStatus(status);
    }

    public int countToday() {
        return fallEventMapper.countToday();
    }

    public List<Map<String, Object>> countGroupByHour() {
        return fallEventMapper.countGroupByHour();
    }

    /**
     * 生成跌倒事件：写入事件表后由数据库触发器自动创建 PENDING 预警，并记录时间线。
     */
    @Transactional(rollbackFor = Exception.class)
    public FallEvent createEvent(FallEvent event) {
        if (event.getEventNo() == null || event.getEventNo().isBlank()) {
            event.setEventNo(generateEventNo(event.getEventTime()));
        }
        if (event.getStatus() == null) {
            event.setStatus(AlertStateMachine.PENDING);
        }
        if (event.getSourceType() == null) {
            event.setSourceType("REPORT");
        }
        if (event.getSeverity() == null) {
            event.setSeverity("HIGH");
        }
        if (event.getEventTime() == null) {
            event.setEventTime(LocalDateTime.now());
        }
        fallEventMapper.insert(event);
        timelineService.record(event.getId(), EventTimelineService.ACTION_CREATE, "system", "SYSTEM",
                "事件生成（来源：" + event.getSourceType() + "）");
        return fallEventMapper.findById(event.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void claim(Long eventId, String operator, String operatorRole) {
        requireEvent(eventId);
        timelineService.record(eventId, EventTimelineService.ACTION_CLAIM, operator, operatorRole, "认领事件");
    }

    @Transactional(rollbackFor = Exception.class)
    public void handle(Long eventId, String operator, String operatorRole, String detail) {
        requireEvent(eventId);
        timelineService.record(eventId, EventTimelineService.ACTION_HANDLE, operator, operatorRole,
                detail == null || detail.isBlank() ? "现场处置" : detail);
    }

    @Transactional(rollbackFor = Exception.class)
    public void archive(Long eventId, String operator, String operatorRole) {
        FallEvent event = requireEvent(eventId);
        if ("ARCHIVED".equals(event.getStatus())) {
            return;
        }
        fallEventMapper.updateStatus(eventId, "ARCHIVED");
        timelineService.record(eventId, EventTimelineService.ACTION_ARCHIVE, operator, operatorRole, "处置完成，归档");
    }

    private FallEvent requireEvent(Long eventId) {
        FallEvent event = fallEventMapper.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("事件不存在");
        }
        return event;
    }

    private String generateEventNo(LocalDateTime eventTime) {
        LocalDateTime time = eventTime == null ? LocalDateTime.now() : eventTime;
        int seq = SEQUENCE.updateAndGet(v -> v >= 9999 ? 1 : v + 1);
        return "EV" + EVENT_NO_DATE.format(time) + String.format("%04d", seq);
    }
}
