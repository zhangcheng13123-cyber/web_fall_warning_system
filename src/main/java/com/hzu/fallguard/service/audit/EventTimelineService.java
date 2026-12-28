package com.hzu.fallguard.service.audit;

import com.hzu.fallguard.entity.EventTimeline;
import com.hzu.fallguard.mapper.EventTimelineMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 事件处置时间线服务：记录事件从生成到归档的每一步操作，形成审计闭环。
 */
@Service
public class EventTimelineService {

    public static final String ACTION_CREATE = "CREATE";
    public static final String ACTION_CLAIM = "CLAIM";
    public static final String ACTION_HANDLE = "HANDLE";
    public static final String ACTION_CONFIRM = "CONFIRM";
    public static final String ACTION_REJECT = "REJECT";
    public static final String ACTION_ESCALATE = "ESCALATE";
    public static final String ACTION_ARCHIVE = "ARCHIVE";

    @Autowired
    private EventTimelineMapper eventTimelineMapper;

    public void record(Long eventId, String action, String operator, String operatorRole, String detail) {
        EventTimeline timeline = new EventTimeline();
        timeline.setEventId(eventId);
        timeline.setAction(action);
        timeline.setOperator(operator);
        timeline.setOperatorRole(operatorRole);
        timeline.setDetail(detail);
        timeline.setCreateTime(LocalDateTime.now());
        eventTimelineMapper.insert(timeline);
    }

    public List<EventTimeline> listByEvent(Long eventId) {
        return eventTimelineMapper.findByEventId(eventId);
    }

    public int countAll() {
        return eventTimelineMapper.countAll();
    }
}
