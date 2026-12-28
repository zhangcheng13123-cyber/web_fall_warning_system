package com.hzu.fallguard.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hzu.fallguard.dto.EventReportForm;
import com.hzu.fallguard.util.DeviceNoUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 上报报文解析服务：使用 fastjson 解析雷达设备上报的 JSON 报文。
 */
@Service
public class EventParseService {

    private static final DateTimeFormatter REPORT_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public EventReportForm parse(String rawJson) {
        if (StringUtils.isBlank(rawJson)) {
            throw new IllegalArgumentException("上报报文为空");
        }
        JSONObject body = JSON.parseObject(rawJson);
        if (body == null) {
            throw new IllegalArgumentException("上报报文不是合法 JSON");
        }
        String deviceNo = DeviceNoUtil.normalize(body.getString("deviceNo"));
        if (!DeviceNoUtil.isValidDeviceNo(deviceNo)) {
            throw new IllegalArgumentException("设备编号格式应为 RD-XX-000");
        }

        EventReportForm form = new EventReportForm();
        form.setDeviceNo(deviceNo);
        String eventTime = body.getString("eventTime");
        form.setEventTime(StringUtils.isBlank(eventTime)
                ? LocalDateTime.now()
                : LocalDateTime.parse(eventTime.trim(), REPORT_TIME));
        form.setConfidence(body.getBigDecimal("confidence") == null
                ? new BigDecimal("0.80")
                : body.getBigDecimal("confidence"));
        form.setSeverity(StringUtils.defaultIfBlank(body.getString("severity"), "HIGH"));
        return form;
    }
}
