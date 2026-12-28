package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.ReplaySession;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReplaySessionMapper {

    List<ReplaySession> findAll();

    ReplaySession findById(@Param("id") Long id);

    int insert(ReplaySession session);

    int updateProgress(@Param("id") Long id, @Param("cursor") Integer cursor);

    int updateStatus(@Param("id") Long id,
                     @Param("status") String status,
                     @Param("startTime") LocalDateTime startTime,
                     @Param("endTime") LocalDateTime endTime);
}
