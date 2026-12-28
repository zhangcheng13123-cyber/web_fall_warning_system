package com.hzu.fallguard.service;

import com.hzu.fallguard.entity.OperationLog;
import com.hzu.fallguard.mapper.OperationLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志查询服务。
 */
@Service
public class OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    public List<OperationLog> findList(String username, LocalDateTime startTime, LocalDateTime endTime) {
        return operationLogMapper.findList(username, startTime, endTime);
    }

    public int countAll() {
        return operationLogMapper.countAll();
    }
}
