package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.Device;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface DeviceMapper {

    List<Device> findAll(@Param("keyword") String keyword, @Param("onlineStatus") Integer onlineStatus);

    Device findById(@Param("id") Long id);

    Device findByDeviceNo(@Param("deviceNo") String deviceNo);

    int insert(Device device);

    int update(Device device);

    int deleteById(@Param("id") Long id);

    int updateHeartbeat(@Param("id") Long id, @Param("lastHeartbeat") LocalDateTime lastHeartbeat);

    int markOfflineBefore(@Param("cutoff") LocalDateTime cutoff);

    int countByOnlineStatus(@Param("onlineStatus") Integer onlineStatus);

    List<Device> findAllOnline();
}
