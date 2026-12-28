package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.FallEvent;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface FallEventMapper {

    FallEvent findById(@Param("id") Long id);

    List<FallEvent> findList(@Param("eventNo") String eventNo,
                             @Param("elderName") String elderName,
                             @Param("status") String status,
                             @Param("startTime") LocalDateTime startTime,
                             @Param("endTime") LocalDateTime endTime);

    int insert(FallEvent event);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int countByStatus(@Param("status") String status);

    int countToday();

    List<FallEvent> findRecent(@Param("limit") int limit);

    List<Map<String, Object>> countGroupByHour();

    List<Map<String, Object>> countGroupByLocation();

    List<Map<String, Object>> countGroupBySeverity();
}
