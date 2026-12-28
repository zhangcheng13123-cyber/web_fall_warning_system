package com.hzu.fallguard.job;

import com.hzu.fallguard.service.alert.AlertService;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

/**
 * 预警超时任务：扫描超时未确认的预警并自动升级通知家属。
 */
@Component
public class AlertTimeoutJob extends QuartzJobBean {

    private static final Logger log = LoggerFactory.getLogger(AlertTimeoutJob.class);

    @Autowired
    private AlertService alertService;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        int escalated = alertService.escalateTimeoutAlerts();
        if (escalated > 0) {
            log.info("预警超时巡检：{} 条预警已自动升级", escalated);
        }
    }
}
