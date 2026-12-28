package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.DatasetManifest;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DatasetManifestMapper {

    List<DatasetManifest> findAll(@Param("splitGroup") String splitGroup);

    DatasetManifest findById(@Param("id") Long id);

    DatasetManifest findByGroupAndProtocol(@Param("splitGroup") String splitGroup,
                                           @Param("protocol") String protocol);

    int insertBatch(@Param("list") List<DatasetManifest> list);

    int update(DatasetManifest manifest);

    int deleteAll();

    int countAll();
}
