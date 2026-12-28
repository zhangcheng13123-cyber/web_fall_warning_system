package com.hzu.fallguard.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 设备上报报文解析结果：由 EventParseService 从原始 JSON 解析得到。
 */
public class EventReportForm {

    private String deviceNo;
    private LocalDateTime eventTime;
    private BigDecimal confidence;
    private String severity;

    public String getDeviceNo() {
        return deviceNo;
    }

    public void setDeviceNo(String deviceNo) {
        this.deviceNo = deviceNo;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }
}
