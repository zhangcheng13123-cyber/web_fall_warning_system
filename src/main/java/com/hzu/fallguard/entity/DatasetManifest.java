package com.hzu.fallguard.entity;

import java.time.LocalDateTime;

public class DatasetManifest {

    private Long id;
    private String datasetName;
    private String sourceUrl;
    private String sourceSha256;
    private String splitGroup;
    private String protocol;
    private String subjectIds;
    private Integer recordingCount;
    private LocalDateTime importTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDatasetName() {
        return datasetName;
    }

    public void setDatasetName(String datasetName) {
        this.datasetName = datasetName;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public String getSourceSha256() {
        return sourceSha256;
    }

    public void setSourceSha256(String sourceSha256) {
        this.sourceSha256 = sourceSha256;
    }

    public String getSplitGroup() {
        return splitGroup;
    }

    public void setSplitGroup(String splitGroup) {
        this.splitGroup = splitGroup;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getSubjectIds() {
        return subjectIds;
    }

    public void setSubjectIds(String subjectIds) {
        this.subjectIds = subjectIds;
    }

    public Integer getRecordingCount() {
        return recordingCount;
    }

    public void setRecordingCount(Integer recordingCount) {
        this.recordingCount = recordingCount;
    }

    public LocalDateTime getImportTime() {
        return importTime;
    }

    public void setImportTime(LocalDateTime importTime) {
        this.importTime = importTime;
    }
}
