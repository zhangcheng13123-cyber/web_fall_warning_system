package com.hzu.fallguard.service.alert;

import com.hzu.fallguard.entity.AlertRecord;
import com.hzu.fallguard.entity.FallEvent;
import com.hzu.fallguard.mapper.AlertRecordMapper;
import com.hzu.fallguard.mapper.FallEventMapper;
import com.hzu.fallguard.service.audit.EventTimelineService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 预警服务：人机协同分级预警的确认、驳回与超时升级。
 */
@Service
public class AlertService {

    private static final Logger log = LoggerFactory.getLogger(AlertService.class);

    @Autowired
    private AlertRecordMapper alertRecordMapper;

    @Autowired
    private FallEventMapper fallEventMapper;

    @Autowired
    private AlertStateMachine stateMachine;

    @Autowired
    private EscalationPolicy escalationPolicy;

    @Autowired
    private MailAlertService mailAlertService;

    @Autowired
    private EventTimelineService timelineService;

    @Value("${fallguard.alert.auto-escalate:true}")
    private boolean autoEscalate;

    public List<AlertRecord> findList(String confirmStatus) {
        return alertRecordMapper.findList(confirmStatus);
    }

    public List<AlertRecord> findByEventId(Long eventId) {
        return alertRecordMapper.findByEventId(eventId);
    }

    public int countByConfirmStatus(String confirmStatus) {
        return alertRecordMapper.countByConfirmStatus(confirmStatus);
    }

    /**
     * 人工确认或驳回预警：校验状态机后同步预警与事件状态并写入时间线。
     */
    @Transactional(rollbackFor = Exception.class)
    public AlertRecord confirm(Long eventId, String action, String remark, String operator, String operatorRole) {
        FallEvent event = fallEventMapper.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("事件不存在");
        }
        AlertRecord alert = currentAlert(eventId);
        if (alert == null) {
            throw new IllegalStateException("事件未关联预警记录");
        }
        String target = stateMachine.resolveTarget(action);
        if (AlertStateMachine.ESCALATED.equals(target)) {
            throw new IllegalArgumentException("升级动作仅由超时任务自动触发");
        }
        stateMachine.assertTransfer(alert.getConfirmStatus(), target);

        LocalDateTime now = LocalDateTime.now();
        alertRecordMapper.updateConfirm(alert.getId(), target, operator, now);
        fallEventMapper.updateStatus(eventId, target);

        String timelineAction = AlertStateMachine.CONFIRMED.equals(target)
                ? EventTimelineService.ACTION_CONFIRM
                : EventTimelineService.ACTION_REJECT;
        timelineService.record(eventId, timelineAction, operator, operatorRole,
                remark == null || remark.isBlank()
                        ? (AlertStateMachine.CONFIRMED.equals(target) ? "人工确认为真实跌倒" : "判定为误报")
                        : remark);
        return alertRecordMapper.findById(alert.getId());
    }

    /**
     * 超时未确认的预警自动升级并通知家属。
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean escalate(AlertRecord alert) {
        if (!stateMachine.canTransfer(alert.getConfirmStatus(), AlertStateMachine.ESCALATED)) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        String escalateTo = escalationPolicy.escalateTo();
        alertRecordMapper.updateEscalate(alert.getId(), AlertStateMachine.ESCALATED, now, escalateTo);

        FallEvent event = fallEventMapper.findById(alert.getEventId());
        String elderName = event == null ? "未知老人" : event.getElderName();
        String eventNo = event == null ? "-" : event.getEventNo();
        timelineService.record(alert.getEventId(), EventTimelineService.ACTION_ESCALATE, "system", "SYSTEM",
                "超时未确认，自动升级通知 " + escalateTo);
        mailAlertService.sendAlertMail(escalateTo,
                "跌倒预警升级通知：" + eventNo,
                "老人 " + elderName + " 的跌倒预警超时未确认，请及时核实。事件编号：" + eventNo);
        return true;
    }

    /**
     * 扫描超时未确认的预警并逐条升级，返回升级条数。
     */
    public int escalateTimeoutAlerts() {
        if (!autoEscalate) {
            return 0;
        }
        List<AlertRecord> timeouts = alertRecordMapper.findTimeoutPending(escalationPolicy.cutoff());
        int escalated = 0;
        for (AlertRecord alert : timeouts) {
            try {
                if (escalate(alert)) {
                    escalated++;
                }
            } catch (Exception e) {
                log.warn("预警升级失败 alertId={}: {}", alert.getId(), e.getMessage());
            }
        }
        return escalated;
    }

    private AlertRecord currentAlert(Long eventId) {
        List<AlertRecord> alerts = alertRecordMapper.findByEventId(eventId);
        if (alerts.isEmpty()) {
            return null;
        }
        return alerts.stream()
                .filter(a -> AlertStateMachine.PENDING.equals(a.getConfirmStatus()))
                .findFirst()
                .orElse(alerts.get(0));
    }
}
