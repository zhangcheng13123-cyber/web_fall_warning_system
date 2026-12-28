package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.AlertConfirmForm;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.AlertRecord;
import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.interceptor.AuthInterceptor;
import com.hzu.fallguard.service.alert.AlertService;
import com.hzu.fallguard.service.alert.EscalationPolicy;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 预警通知接口：预警列表、人工确认/驳回与手动升级。
 */
@RestController
@RequestMapping("/api/alert")
public class AlertController {

    @Autowired
    private AlertService alertService;

    @Autowired
    private EscalationPolicy escalationPolicy;

    @GetMapping
    public Result<List<AlertRecord>> list(@RequestParam(required = false) String confirmStatus) {
        return Result.ok(alertService.findList(confirmStatus));
    }

    /**
     * 升级策略：供前端计算待确认预警的剩余确认时间。
     */
    @GetMapping("/policy")
    public Result<Map<String, Object>> policy() {
        Map<String, Object> data = new HashMap<>();
        data.put("timeoutSeconds", escalationPolicy.timeoutSeconds());
        data.put("escalateTo", escalationPolicy.escalateTo());
        return Result.ok(data);
    }

    @PostMapping("/confirm")
    @OperLog("确认预警")
    public Result<AlertRecord> confirm(@RequestBody AlertConfirmForm form, HttpSession session) {
        SysUser user = (SysUser) session.getAttribute(AuthInterceptor.SESSION_USER);
        return Result.ok(alertService.confirm(form.getEventId(), form.getAction(), form.getRemark(),
                user.getUsername(), user.getRoleCode()));
    }

    @PostMapping("/event/{eventId}/escalate")
    @OperLog("升级预警")
    public Result<Void> escalate(@PathVariable Long eventId) {
        AlertRecord alert = alertService.findByEventId(eventId).stream()
                .filter(a -> "PENDING".equals(a.getConfirmStatus()))
                .findFirst()
                .orElse(null);
        if (alert == null) {
            return Result.fail("没有待确认的预警记录");
        }
        return alertService.escalate(alert) ? Result.ok() : Result.fail("当前预警状态不支持升级");
    }
}
