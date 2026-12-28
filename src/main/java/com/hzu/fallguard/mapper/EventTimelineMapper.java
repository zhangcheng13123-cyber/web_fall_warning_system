package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.EventTimeline;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface EventTimelineMapper {

    List<EventTimeline> findByEventId(@Param("eventId") Long eventId);

    int insert(EventTimeline timeline);

    int countAll();
}
