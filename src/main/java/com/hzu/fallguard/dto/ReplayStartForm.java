package com.hzu.fallguard.dto;

/**
 * 回放会话表单：会话名称、数据集元数据ID、回放倍速。
 */
public class ReplayStartForm {

    private String sessionName;
    private Long manifestId;
    private Integer speed;

    public String getSessionName() {
        return sessionName;
    }

    public void setSessionName(String sessionName) {
        this.sessionName = sessionName;
    }

    public Long getManifestId() {
        return manifestId;
    }

    public void setManifestId(Long manifestId) {
        this.manifestId = manifestId;
    }

    public Integer getSpeed() {
        return speed;
    }

    public void setSpeed(Integer speed) {
        this.speed = speed;
    }
}
