package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.Elder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ElderMapper {

    List<Elder> findAll(@Param("keyword") String keyword, @Param("status") Integer status);

    Elder findById(@Param("id") Long id);

    int insert(Elder elder);

    int update(Elder elder);

    int deleteById(@Param("id") Long id);

    int countByStatus(@Param("status") Integer status);
}
