package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 系统用户接口：账号维护与启停。
 */
@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService sysUserService;

    @GetMapping
    public Result<List<SysUser>> list(@RequestParam(required = false) String keyword) {
        List<SysUser> users = sysUserService.findAll(keyword);
        users.forEach(user -> user.setPasswordHash(null));
        return Result.ok(users);
    }

    @PostMapping
    @OperLog("新增系统用户")
    public Result<Void> create(@RequestBody SysUser user) {
        sysUserService.create(user);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @OperLog("修改系统用户")
    public Result<Void> update(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        sysUserService.update(user);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    @OperLog("启停系统用户")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        sysUserService.updateStatus(id, body.get("status"));
        return Result.ok();
    }
}
