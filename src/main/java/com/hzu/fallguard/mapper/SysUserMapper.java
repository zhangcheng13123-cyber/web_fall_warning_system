package com.hzu.fallguard.mapper;

import com.hzu.fallguard.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysUserMapper {

    SysUser findByUsername(@Param("username") String username);

    SysUser findById(@Param("id") Long id);

    List<SysUser> findAll(@Param("keyword") String keyword);

    int insert(SysUser user);

    int update(SysUser user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int countByUsername(@Param("username") String username);
}
