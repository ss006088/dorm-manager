package com.dorm.service.impl;

import com.dorm.entity.DormNotice;
import com.dorm.mapper.DormNoticeMapper;
import com.dorm.service.DormNoticeService;
import com.dorm.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DormNoticeServiceImpl implements DormNoticeService {

    @Autowired
    private DormNoticeMapper dormNoticeMapper;

    @Override
    public List<DormNotice> list(Integer dormId) {
        return dormNoticeMapper.selectByDormId(dormId);
    }

    @Override
    public void add(DormNotice notice) {
        if (notice.getTitle() == null || notice.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("公告内容不能为空");
        }
        notice.setTime(DateTimeUtil.now());
        dormNoticeMapper.insert(notice);
    }
}