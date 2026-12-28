package com.hzu.fallguard.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class FallEvent {

    private Long id;
    private String eventNo;
    private Long deviceId;
    private Long elderId;
    private LocalDateTime eventTime;
    private BigDecimal confidence;
    private String sourceType;
    private String datasetRecordingId;
    private Long replaySessionId;
    private String status;
    private String severity;
    private LocalDateTime createTime;

    /** 列表与详情展示用：关联的老人姓名、房间与设备编号，不落库 */
    private String elderName;
    private String roomNo;
    private String deviceNo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEventNo() {
        return eventNo;
    }

    public void setEventNo(String eventNo) {
        this.eventNo = eventNo;
    }

    public Long getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public Long getElderId() {
        return elderId;
    }

    public void setElderId(Long elderId) {
        this.elderId = elderId;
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

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public String getDatasetRecordingId() {
        return datasetRecordingId;
    }

    public void setDatasetRecordingId(String datasetRecordingId) {
        this.datasetRecordingId = datasetRecordingId;
    }

    public Long getReplaySessionId() {
        return replaySessionId;
    }

    public void setReplaySessionId(Long replaySessionId) {
        this.replaySessionId = replaySessionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSeverity() {
        return severity;
    }

    public void setSeverity(String severity) {
        this.severity = severity;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public String getElderName() {
        return elderName;
    }

    public void setElderName(String elderName) {
        this.elderName = elderName;
    }

    public String getRoomNo() {
        return roomNo;
    }

    public void setRoomNo(String roomNo) {
        this.roomNo = roomNo;
    }

    public String getDeviceNo() {
        return deviceNo;
    }

    public void setDeviceNo(String deviceNo) {
        this.deviceNo = deviceNo;
    }
}
