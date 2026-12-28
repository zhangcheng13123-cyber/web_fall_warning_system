package com.hzu.fallguard.controller;

import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.Device;
import com.hzu.fallguard.entity.FallEvent;
import com.hzu.fallguard.service.DeviceService;
import com.hzu.fallguard.service.FallEventService;
import com.hzu.fallguard.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 实时监测接口：总览指标、最新事件与设备在线列表。
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private StatService statService;

    @Autowired
    private FallEventService fallEventService;

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<Map<String, Object>> dashboard() {
        List<FallEvent> recent = fallEventService.findRecent(10);
        List<Device> devices = deviceService.findAll(null, null);

        Map<String, Object> data = new HashMap<>();
        data.put("overview", statService.overview());
        data.put("recentEvents", recent);
        data.put("devices", devices);
        data.put("onlineCount", deviceService.countByOnlineStatus(1));
        data.put("offlineCount", deviceService.countByOnlineStatus(0));
        return Result.ok(data);
    }
}
