package com.hzu.fallguard.service;

import com.hzu.fallguard.entity.FallEvent;
import com.hzu.fallguard.mapper.FallEventMapper;
import com.hzu.fallguard.mapper.StatMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 统计报表服务：按日跌倒统计视图、总览指标与分布聚合。
 */
@Service
public class StatService {

    @Autowired
    private StatMapper statMapper;

    @Autowired
    private FallEventMapper fallEventMapper;

    public List<Map<String, Object>> dailyStat(String startDate, String endDate) {
        return statMapper.selectDailyStat(startDate, endDate);
    }

    public Map<String, Object> overview() {
        return statMapper.selectOverview();
    }

    public List<Map<String, Object>> countGroupByHour() {
        return fallEventMapper.countGroupByHour();
    }

    public List<Map<String, Object>> countGroupByLocation() {
        return fallEventMapper.countGroupByLocation();
    }

    public List<Map<String, Object>> countGroupBySeverity() {
        return fallEventMapper.countGroupBySeverity();
    }
}
