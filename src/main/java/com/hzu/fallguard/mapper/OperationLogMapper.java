package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.OperationLog;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OperationLogMapper {

    int insert(OperationLog log);

    List<OperationLog> findList(@Param("username") String username,
                                @Param("startTime") LocalDateTime startTime,
                                @Param("endTime") LocalDateTime endTime);

    int countAll();
}
