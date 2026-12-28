package com.hzu.fallguard.controller;

import com.hzu.fallguard.aspect.OperLog;
import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.entity.Elder;
import com.hzu.fallguard.service.ElderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 老人档案接口。
 */
@RestController
@RequestMapping("/api/elder")
public class ElderController {

    @Autowired
    private ElderService elderService;

    @GetMapping
    public Result<List<Elder>> list(@RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Integer status) {
        return Result.ok(elderService.findAll(keyword, status));
    }

    @GetMapping("/{id}")
    public Result<Elder> detail(@PathVariable Long id) {
        return Result.ok(elderService.findById(id));
    }

    @PostMapping
    @OperLog("新增老人档案")
    public Result<Void> create(@RequestBody Elder elder) {
        elderService.create(elder);
        return Result.ok();
    }

    @PutMapping("/{id}")
    @OperLog("修改老人档案")
    public Result<Void> update(@PathVariable Long id, @RequestBody Elder elder) {
        elder.setId(id);
        elderService.update(elder);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @OperLog("删除老人档案")
    public Result<Void> delete(@PathVariable Long id) {
        elderService.delete(id);
        return Result.ok();
    }
}
