package com.hzu.fallguard.service;

import com.hzu.fallguard.entity.Device;
import com.hzu.fallguard.mapper.DeviceMapper;
import com.hzu.fallguard.util.DeviceNoUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 雷达设备服务：台账维护、心跳上报、在线状态缓存与离线标记。
 */
@Service
public class DeviceService {

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private RedisService redisService;

    public List<Device> findAll(String keyword, Integer onlineStatus) {
        return deviceMapper.findAll(keyword, onlineStatus);
    }

    public Device findById(Long id) {
        return deviceMapper.findById(id);
    }

    public Device findByDeviceNo(String deviceNo) {
        return deviceMapper.findByDeviceNo(DeviceNoUtil.normalize(deviceNo));
    }

    public boolean create(Device device) {
        String deviceNo = DeviceNoUtil.normalize(device.getDeviceNo());
        if (!DeviceNoUtil.isValidDeviceNo(deviceNo)) {
            throw new IllegalArgumentException("设备编号格式应为 RD-XX-000");
        }
        if (deviceMapper.findByDeviceNo(deviceNo) != null) {
            throw new IllegalArgumentException("设备编号已存在");
        }
        device.setDeviceNo(deviceNo);
        if (device.getOnlineStatus() == null) {
            device.setOnlineStatus(0);
        }
        device.setLastHeartbeat(LocalDateTime.now());
        return deviceMapper.insert(device) > 0;
    }

    public boolean update(Device device) {
        String deviceNo = DeviceNoUtil.normalize(device.getDeviceNo());
        if (!DeviceNoUtil.isValidDeviceNo(deviceNo)) {
            throw new IllegalArgumentException("设备编号格式应为 RD-XX-000");
        }
        device.setDeviceNo(deviceNo);
        return deviceMapper.update(device) > 0;
    }

    public boolean delete(Long id) {
        redisService.delete(RedisService.KEY_DEVICE_ONLINE + id);
        return deviceMapper.deleteById(id) > 0;
    }

    /**
     * 设备心跳：刷新最后心跳时间、置为在线并写入 Redis 在线缓存。
     */
    public boolean heartbeat(String deviceNo) {
        Device device = findByDeviceNo(deviceNo);
        if (device == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        deviceMapper.updateHeartbeat(device.getId(), now);
        redisService.set(RedisService.KEY_DEVICE_ONLINE + device.getId(), now.toString(), Duration.ofMinutes(30));
        return true;
    }

    /**
     * 标记超时未心跳的设备为离线，返回受影响条数。
     */
    public int markOfflineBefore(LocalDateTime cutoff) {
        int affected = deviceMapper.markOfflineBefore(cutoff);
        if (affected > 0) {
            for (Device device : deviceMapper.findAllOnline()) {
                if (device.getLastHeartbeat() != null && device.getLastHeartbeat().isBefore(cutoff)) {
                    redisService.delete(RedisService.KEY_DEVICE_ONLINE + device.getId());
                }
            }
        }
        return affected;
    }

    public List<Device> findAllOnline() {
        return deviceMapper.findAllOnline();
    }

    public int countByOnlineStatus(Integer onlineStatus) {
        return deviceMapper.countByOnlineStatus(onlineStatus);
    }

    public boolean isOnlineInCache(Long deviceId) {
        String value = redisService.get(RedisService.KEY_DEVICE_ONLINE + deviceId);
        return StringUtils.isNotBlank(value);
    }
}
