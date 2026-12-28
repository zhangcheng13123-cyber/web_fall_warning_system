package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.Device;
import com.hzu.fallguard.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 雷达设备接口：台账维护与心跳上报。
 */
@RestController
@RequestMapping("/api/device")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @GetMapping
    public Result<List<Device>> list(@RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Integer onlineStatus) {
        return Result.ok(deviceService.findAll(keyword, onlineStatus));
    }

    @GetMapping("/{id}")
    public Result<Device> detail(@PathVariable Long id) {
        return Result.ok(deviceService.findById(id));
    }

    @PostMapping
    @OperLog("新增雷达设备")
    public Result<Void> create(@RequestBody Device device) {
        deviceService.create(device);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @OperLog("修改雷达设备")
    public Result<Void> update(@PathVariable Long id, @RequestBody Device device) {
        device.setId(id);
        deviceService.update(device);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @OperLog("删除雷达设备")
    public Result<Void> delete(@PathVariable Long id) {
        deviceService.delete(id);
        return Result.ok();
    }

    @PostMapping("/heartbeat")
    public Result<Void> heartbeat(@RequestBody Map<String, String> body) {
        boolean ok = deviceService.heartbeat(body.get("deviceNo"));
        return ok ? Result.ok() : Result.fail("设备不存在");
    }
}
