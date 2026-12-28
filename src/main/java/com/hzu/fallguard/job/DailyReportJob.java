package com.hzu.fallguard.job;

import com.alibaba.fastjson.JSON;
import com.hzu.fallguard.service.StatService;
import com.hzu.fallguard.service.alert.MailAlertService;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 每日报表任务：生成前一日跌倒统计并缓存至 Redis，同时推送日报邮件。
 */
@Component
public class DailyReportJob extends QuartzJobBean {

    private static final Logger log = LoggerFactory.getLogger(DailyReportJob.class);
    private static final String REPORT_KEY_PREFIX = "report:daily:";

    @Autowired
    private StatService statService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private MailAlertService mailAlertService;

    @Value("${fallguard.alert.escalate-to:family01}")
    private String reportReceiver;

    @Override
    protected void executeInternal(JobExecutionContext context) throws JobExecutionException {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        String date = yesterday.toString();
        List<Map<String, Object>> stats = statService.dailyStat(date, date);
        String payload = JSON.toJSONString(stats);

        stringRedisTemplate.opsForValue().set(REPORT_KEY_PREFIX + date, payload, Duration.ofDays(7));
        mailAlertService.sendAlertMail(reportReceiver, "跌倒监测日报 " + date, buildContent(date, stats));
        log.info("每日报表已生成: date={}, rows={}", date, stats.size());
    }

    private String buildContent(String date, List<Map<String, Object>> stats) {
        if (stats.isEmpty()) {
            return date + " 无跌倒事件记录。";
        }
        Map<String, Object> row = stats.get(0);
        return String.format("%s 跌倒事件 %s 起，确认 %s 起，驳回 %s 起，平均确认耗时 %s 分钟。",
                date, row.get("total_count"), row.get("confirmed_count"),
                row.get("rejected_count"), row.get("avg_confirm_minutes"));
    }
}
