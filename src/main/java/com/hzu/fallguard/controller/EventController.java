package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.EventReportForm;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.AlertRecord;
import com.hzu.fallguard.entity.Device;
import com.hzu.fallguard.entity.EventTimeline;
import com.hzu.fallguard.entity.FallEvent;
import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.interceptor.AuthInterceptor;
import com.hzu.fallguard.service.DeviceService;
import com.hzu.fallguard.service.EventParseService;
import com.hzu.fallguard.service.FallEventService;
import com.hzu.fallguard.service.alert.AlertService;
import com.hzu.fallguard.service.audit.EventTimelineService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 跌倒事件接口：查询、详情、设备上报与处置动作。
 */
@RestController
@RequestMapping("/api/event")
public class EventController {

    @Autowired
    private FallEventService fallEventService;

    @Autowired
    private EventParseService eventParseService;

    @Autowired
    private EventTimelineService timelineService;

    @Autowired
    private AlertService alertService;

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<List<FallEvent>> list(
            @RequestParam(required = false) String eventNo,
            @RequestParam(required = false) String elderName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        return Result.ok(fallEventService.findList(eventNo, elderName, status, startTime, endTime));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        FallEvent event = fallEventService.findById(id);
        if (event == null) {
            return Result.fail("事件不存在");
        }
        List<EventTimeline> timeline = timelineService.listByEvent(id);
        List<AlertRecord> alerts = alertService.findByEventId(id);

        Map<String, Object> data = new HashMap<>();
        data.put("event", event);
        data.put("timeline", timeline);
        data.put("alerts", alerts);
        return Result.ok(data);
    }

    /**
     * 雷达设备上报跌倒事件：报文由 EventParseService 使用 fastjson 解析。
     */
    @PostMapping("/report")
    public Result<FallEvent> report(@RequestBody String rawJson) {
        EventReportForm form = eventParseService.parse(rawJson);
        Device device = deviceService.findByDeviceNo(form.getDeviceNo());
        if (device == null) {
            return Result.fail("设备未登记");
        }
        FallEvent event = new FallEvent();
        event.setDeviceId(device.getId());
        event.setElderId(device.getElderId());
        event.setEventTime(form.getEventTime());
        event.setConfidence(form.getConfidence());
        event.setSeverity(form.getSeverity());
        event.setSourceType("REPORT");
        return Result.ok(fallEventService.createEvent(event));
    }

    @PostMapping("/{id}/claim")
    @OperLog("认领事件")
    public Result<Void> claim(@PathVariable Long id, HttpSession session) {
        SysUser user = currentUser(session);
        fallEventService.claim(id, user.getUsername(), user.getRoleCode());
        return Result.ok();
    }

    @PostMapping("/{id}/handle")
    @OperLog("登记处置")
    public Result<Void> handle(@PathVariable Long id,
                               @RequestBody(required = false) Map<String, String> body,
                               HttpSession session) {
        SysUser user = currentUser(session);
        String detail = body == null ? null : body.get("detail");
        fallEventService.handle(id, user.getUsername(), user.getRoleCode(), detail);
        return Result.ok();
    }

    @PostMapping("/{id}/archive")
    @OperLog("归档事件")
    public Result<Void> archive(@PathVariable Long id, HttpSession session) {
        SysUser user = currentUser(session);
        fallEventService.archive(id, user.getUsername(), user.getRoleCode());
        return Result.ok();
    }

    private SysUser currentUser(HttpSession session) {
        return (SysUser) session.getAttribute(AuthInterceptor.SESSION_USER);
    }
}
