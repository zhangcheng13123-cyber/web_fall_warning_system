package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.ReplayStartForm;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.DatasetManifest;
import com.hzu.fallguard.entity.ReplaySession;
import com.hzu.fallguard.service.replay.ReplayScheduler;
import com.hzu.fallguard.service.replay.ReplayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.List;

/**
 * 仿真回放接口：数据集元数据导入、回放会话控制。
 */
@RestController
@RequestMapping("/api/replay")
public class ReplayController {

    @Autowired
    private ReplayService replayService;

    @Autowired
    private ReplayScheduler replayScheduler;

    @GetMapping("/manifest")
    public Result<List<DatasetManifest>> manifest(@RequestParam(required = false) String splitGroup) {
        return Result.ok(replayService.findManifests(splitGroup));
    }

    @PostMapping("/import")
    @OperLog("导入数据集元数据")
    public Result<Integer> importManifest() throws IOException {
        return Result.ok(replayService.importManifest());
    }

    @GetMapping("/session")
    public Result<List<ReplaySession>> sessions() {
        return Result.ok(replayService.findAll());
    }

    @PostMapping("/session")
    @OperLog("创建回放会话")
    public Result<ReplaySession> create(@RequestBody ReplayStartForm form) {
        ReplaySession session = replayService.createSession(form);
        replayScheduler.start(session.getId(), session.getSpeed());
        return Result.ok(session);
    }

    @PostMapping("/session/{id}/pause")
    @OperLog("暂停回放")
    public Result<Void> pause(@PathVariable Long id) {
        replayScheduler.stop(id);
        replayService.pause(id);
        return Result.ok();
    }

    @PostMapping("/session/{id}/resume")
    @OperLog("继续回放")
    public Result<Void> resume(@PathVariable Long id) {
        ReplaySession session = replayService.findById(id);
        if (session == null) {
            return Result.fail("回放会话不存在");
        }
        replayService.resume(id);
        replayScheduler.start(id, session.getSpeed());
        return Result.ok();
    }

    @PostMapping("/session/{id}/stop")
    @OperLog("停止回放")
    public Result<Void> stop(@PathVariable Long id) {
        replayScheduler.stop(id);
        replayService.stop(id);
        return Result.ok();
    }

    @PostMapping("/session/{id}/step")
    @OperLog("手动推进回放")
    public Result<Boolean> step(@PathVariable Long id) {
        return Result.ok(replayService.step(id));
    }
}
