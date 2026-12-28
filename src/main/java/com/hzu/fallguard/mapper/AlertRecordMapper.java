package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.AlertRecord;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AlertRecordMapper {

    AlertRecord findById(@Param("id") Long id);

    List<AlertRecord> findByEventId(@Param("eventId") Long eventId);

    List<AlertRecord> findList(@Param("confirmStatus") String confirmStatus);

    int insert(AlertRecord record);

    int updateConfirm(@Param("id") Long id,
                      @Param("confirmStatus") String confirmStatus,
                      @Param("confirmBy") String confirmBy,
                      @Param("confirmTime") LocalDateTime confirmTime);

    int updateEscalate(@Param("id") Long id,
                       @Param("confirmStatus") String confirmStatus,
                       @Param("escalateTime") LocalDateTime escalateTime,
                       @Param("escalateTo") String escalateTo);

    List<AlertRecord> findTimeoutPending(@Param("cutoff") LocalDateTime cutoff);

    int countByConfirmStatus(@Param("confirmStatus") String confirmStatus);
}
