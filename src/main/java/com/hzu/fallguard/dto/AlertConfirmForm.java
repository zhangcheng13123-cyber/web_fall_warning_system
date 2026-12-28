package com.hzu.fallguard.dto;

/**
 * 预警处置表单：事件ID、处置动作（confirm/reject）与备注。
 */
public class AlertConfirmForm {

    private Long eventId;
    private String action;
    private String remark;

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
