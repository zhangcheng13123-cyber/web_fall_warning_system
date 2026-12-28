package com.hzu.fallguard.service;

import com.hzu.fallguard.entity.SysUser;
import com.hzu.fallguard.mapper.SysUserMapper;
import com.hzu.fallguard.util.DigestUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统用户服务：登录校验、用户维护。
 */
@Service
public class SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    public SysUser login(String username, String rawPassword) {
        if (StringUtils.isBlank(username) || StringUtils.isBlank(rawPassword)) {
            return null;
        }
        SysUser user = sysUserMapper.findByUsername(username.trim());
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            return null;
        }
        return DigestUtil.matches(rawPassword, user.getPasswordHash()) ? user : null;
    }

    public List<SysUser> findAll(String keyword) {
        return sysUserMapper.findAll(keyword);
    }

    public SysUser findById(Long id) {
        return sysUserMapper.findById(id);
    }

    public boolean create(SysUser user) {
        if (sysUserMapper.countByUsername(user.getUsername()) > 0) {
            throw new IllegalArgumentException("账号已存在");
        }
        user.setPasswordHash(DigestUtil.md5Hex(StringUtils.defaultIfBlank(user.getPasswordHash(), "123456")));
        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        return sysUserMapper.insert(user) > 0;
    }

    public boolean update(SysUser user) {
        if (StringUtils.isNotBlank(user.getPasswordHash())) {
            user.setPasswordHash(DigestUtil.md5Hex(user.getPasswordHash()));
        } else {
            user.setPasswordHash(null);
        }
        return sysUserMapper.update(user) > 0;
    }

    public boolean updateStatus(Long id, Integer status) {
        return sysUserMapper.updateStatus(id, status) > 0;
    }
}
