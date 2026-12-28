package com.hzu.fallguard.controller;

import com.hzu.fallguard.dto.Result;
import com.hzu.fallguard.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计报表接口：按日统计、总览指标与分布聚合。
 */
@RestController
@RequestMapping("/api/stat")
public class StatController {

    @Autowired
    private StatService statService;

    @GetMapping("/daily")
    public Result<List<Map<String, Object>>> daily(@RequestParam(required = false) String startDate,
                                                   @RequestParam(required = false) String endDate) {
        return Result.ok(statService.dailyStat(startDate, endDate));
    }

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(statService.overview());
    }

    @GetMapping("/hour")
    public Result<List<Map<String, Object>>> byHour() {
        return Result.ok(statService.countGroupByHour());
    }

    @GetMapping("/location")
    public Result<List<Map<String, Object>>> byLocation() {
        return Result.ok(statService.countGroupByLocation());
    }

    @GetMapping("/severity")
    public Result<List<Map<String, Object>>> bySeverity() {
        return Result.ok(statService.countGroupBySeverity());
    }
}
