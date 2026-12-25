package com.dorm.service.impl;

import com.dorm.entity.DormInfo;
import com.dorm.mapper.DormInfoMapper;
import com.dorm.service.DormInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DormInfoServiceImpl implements DormInfoService {

    @Autowired
    private DormInfoMapper dormInfoMapper;

    @Override
    public DormInfo getById(Integer id) {
        return dormInfoMapper.selectById(id);
    }
}