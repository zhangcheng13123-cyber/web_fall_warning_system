package com.hzu.fallguard.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 统计报表查询：视图 v_fall_stat_daily 与聚合查询。
 */
public interface StatMapper {

    List<Map<String, Object>> selectDailyStat(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate);

    Map<String, Object> selectOverview();
}
