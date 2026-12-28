package com.hzu.fallguard.job;

import com.hzu.fallguard.service.DeviceService;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 设备离线巡检任务：超过心跳阈值未上报的设备标记为离线。
 */
@Component
public class DeviceOfflineJob extends QuartzJobBean {

    private static final Logger log = LoggerFactory.getLogger(DeviceOfflineJob.class);

    @Autowired
    private DeviceService deviceService;

    @Value("${fallguard.device.offline-seconds:180}")
    private long offlineSeconds;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        LocalDateTime cutoff = LocalDateTime.now().minusSeconds(offlineSeconds);
        int affected = deviceService.markOfflineBefore(cutoff);
        if (affected > 0) {
            log.info("设备离线巡检：{} 台设备超过 {} 秒未心跳，已标记离线", affected, offlineSeconds);
        }
    }
}
