package com.hzu.fallguard.config;

import com.hzu.fallguard.job.AlertTimeoutJob;
import com.hzu.fallguard.job.DailyReportJob;
import com.hzu.fallguard.job.DeviceOfflineJob;
import org.quartz.CronScheduleBuilder;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.SimpleScheduleBuilder;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Quartz 定时任务配置：设备离线巡检、预警超时升级、每日报表生成。
 */
@Configuration
public class QuartzConfig {

    @Bean
    public JobDetail deviceOfflineJobDetail() {
        return JobBuilder.newJob(DeviceOfflineJob.class)
                .withIdentity("deviceOfflineJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger deviceOfflineTrigger(JobDetail deviceOfflineJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(deviceOfflineJobDetail)
                .withIdentity("deviceOfflineTrigger")
                .startNow()
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(60)
                        .repeatForever()
                        .withMisfireHandlingInstructionNextWithRemainingCount())
                .build();
    }

    @Bean
    public JobDetail alertTimeoutJobDetail() {
        return JobBuilder.newJob(AlertTimeoutJob.class)
                .withIdentity("alertTimeoutJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger alertTimeoutTrigger(JobDetail alertTimeoutJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(alertTimeoutJobDetail)
                .withIdentity("alertTimeoutTrigger")
                .startNow()
                .withSchedule(SimpleScheduleBuilder.simpleSchedule()
                        .withIntervalInSeconds(30)
                        .repeatForever()
                        .withMisfireHandlingInstructionNextWithRemainingCount())
                .build();
    }

    @Bean
    public JobDetail dailyReportJobDetail() {
        return JobBuilder.newJob(DailyReportJob.class)
                .withIdentity("dailyReportJob")
                .storeDurably()
                .build();
    }

    @Bean
    public Trigger dailyReportTrigger(JobDetail dailyReportJobDetail) {
        return TriggerBuilder.newTrigger()
                .forJob(dailyReportJobDetail)
                .withIdentity("dailyReportTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule("0 0 8 * * ?")
                        .withMisfireHandlingInstructionDoNothing())
                .build();
    }
}
