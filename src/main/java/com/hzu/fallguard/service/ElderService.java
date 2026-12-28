package com.hzu.fallguard.service;

import com.hzu.fallguard.entity.Elder;
import com.hzu.fallguard.mapper.ElderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 老人档案服务。
 */
@Service
public class ElderService {

    @Autowired
    private ElderMapper elderMapper;

    public List<Elder> findAll(String keyword, Integer status) {
        return elderMapper.findAll(keyword, status);
    }

    public Elder findById(Long id) {
        return elderMapper.findById(id);
    }

    public boolean create(Elder elder) {
        if (elder.getStatus() == null) {
            elder.setStatus(1);
        }
        return elderMapper.insert(elder) > 0;
    }

    public boolean update(Elder elder) {
        return elderMapper.update(elder) > 0;
    }

    public boolean delete(Long id) {
        return elderMapper.deleteById(id) > 0;
    }

    public int countByStatus(Integer status) {
        return elderMapper.countByStatus(status);
    }
}
