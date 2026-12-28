package com.hzu.fallguard.service.replay;

import com.hzu.fallguard.dto.ReplayStartForm;
import com.hzu.fallguard.entity.DatasetManifest;
import com.hzu.fallguard.entity.Device;
import com.hzu.fallguard.entity.FallEvent;
import com.hzu.fallguard.entity.ReplaySession;
import com.hzu.fallguard.mapper.DatasetManifestMapper;
import com.hzu.fallguard.mapper.DeviceMapper;
import com.hzu.fallguard.mapper.ReplaySessionMapper;
import com.hzu.fallguard.service.FallEventService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * 仿真回放服务：依据数据集元数据按游标生成跌倒事件，实现数据集驱动的事件回放。
 */
@Service
public class ReplayService {

    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_PAUSED = "PAUSED";
    public static final String STATUS_FINISHED = "FINISHED";
    public static final String STATUS_STOPPED = "STOPPED";

    @Autowired
    private ReplaySessionMapper replaySessionMapper;

    @Autowired
    private DatasetManifestMapper datasetManifestMapper;

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private FallEventService fallEventService;

    @Autowired
    private EventDeduplicator eventDeduplicator;

    @Autowired
    private DatasetManifestParser manifestParser;

    public List<ReplaySession> findAll() {
        return replaySessionMapper.findAll();
    }

    public ReplaySession findById(Long id) {
        return replaySessionMapper.findById(id);
    }

    public List<DatasetManifest> findManifests(String splitGroup) {
        return datasetManifestMapper.findAll(splitGroup);
    }

    /**
     * 从 split.json 导入数据集元数据（只读解析，不触碰原始信号文件），按分组与协议做幂等更新。
     */
    @Transactional(rollbackFor = Exception.class)
    public int importManifest() throws IOException {
        List<DatasetManifest> manifests = manifestParser.parse();
        for (DatasetManifest manifest : manifests) {
            DatasetManifest existing = datasetManifestMapper
                    .findByGroupAndProtocol(manifest.getSplitGroup(), manifest.getProtocol());
            if (existing == null) {
                datasetManifestMapper.insertBatch(Collections.singletonList(manifest));
            } else {
                manifest.setId(existing.getId());
                datasetManifestMapper.update(manifest);
            }
        }
        return manifests.size();
    }

    @Transactional(rollbackFor = Exception.class)
    public ReplaySession createSession(ReplayStartForm form) {
        DatasetManifest manifest = datasetManifestMapper.findById(form.getManifestId());
        if (manifest == null) {
            throw new IllegalArgumentException("数据集元数据不存在");
        }
        ReplaySession session = new ReplaySession();
        session.setSessionName(StringUtils.defaultIfBlank(form.getSessionName(),
                "mm-ADL " + manifest.getSplitGroup() + " 组 " + manifest.getProtocol() + " 协议回放"));
        session.setManifestId(manifest.getId());
        session.setSpeed(form.getSpeed() == null || form.getSpeed() <= 0 ? 60 : form.getSpeed());
        session.setStatus(STATUS_RUNNING);
        session.setCursor(0);
        session.setStartTime(LocalDateTime.now());
        replaySessionMapper.insert(session);
        return replaySessionMapper.findById(session.getId());
    }

    /**
     * 推进一次回放：生成下一条录音对应的事件；返回 false 表示会话已结束。
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean step(Long sessionId) {
        ReplaySession session = replaySessionMapper.findById(sessionId);
        if (session == null || !STATUS_RUNNING.equals(session.getStatus())) {
            return false;
        }
        DatasetManifest manifest = datasetManifestMapper.findById(session.getManifestId());
        if (manifest == null) {
            finish(sessionId);
            return false;
        }
        int next = session.getCursor() + 1;
        if (next > manifest.getRecordingCount()) {
            finish(sessionId);
            return false;
        }

        String recordingId = String.format("mmadl-%s-%s-%02d",
                manifest.getSplitGroup(), manifest.getProtocol(), next);
        if (eventDeduplicator.acquire(String.valueOf(sessionId), recordingId)) {
            FallEvent event = buildEvent(session, manifest, recordingId, next);
            fallEventService.createEvent(event);
        }
        replaySessionMapper.updateProgress(sessionId, next);

        if (next >= manifest.getRecordingCount()) {
            finish(sessionId);
            return false;
        }
        return true;
    }

    public void pause(Long sessionId) {
        replaySessionMapper.updateStatus(sessionId, STATUS_PAUSED, null, null);
    }

    public void resume(Long sessionId) {
        replaySessionMapper.updateStatus(sessionId, STATUS_RUNNING, LocalDateTime.now(), null);
    }

    public void stop(Long sessionId) {
        replaySessionMapper.updateStatus(sessionId, STATUS_STOPPED, null, LocalDateTime.now());
    }

    private void finish(Long sessionId) {
        replaySessionMapper.updateStatus(sessionId, STATUS_FINISHED, null, LocalDateTime.now());
    }

    private FallEvent buildEvent(ReplaySession session, DatasetManifest manifest, String recordingId, int seq) {
        List<Device> devices = deviceMapper.findAll(null, null);
        Device device = devices.isEmpty() ? null : devices.get((seq - 1) % devices.size());

        // fall 协议为跌倒事件；lie/sit/walk 协议作为非跌倒对照事件，以低严重度与低置信度区分
        boolean isFall = "fall".equalsIgnoreCase(manifest.getProtocol());
        double baseConfidence = isFall ? 0.70 : 0.20;

        FallEvent event = new FallEvent();
        event.setDeviceId(device == null ? null : device.getId());
        event.setElderId(device == null ? null : device.getElderId());
        event.setEventTime(LocalDateTime.now());
        event.setConfidence(BigDecimal.valueOf(baseConfidence + ((seq * 7) % 25) / 100.0)
                .setScale(2, BigDecimal.ROUND_HALF_UP));
        event.setSourceType("REPLAY");
        event.setDatasetRecordingId(recordingId);
        event.setReplaySessionId(session.getId());
        event.setStatus("PENDING");
        event.setSeverity(isFall ? "HIGH" : "LOW");
        return event;
    }
}
