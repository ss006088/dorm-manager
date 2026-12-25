package com.dorm.service;

import com.dorm.entity.DormNotice;

import java.util.List;

public interface DormNoticeService {

    List<DormNotice> list(Integer dormId);

    void add(DormNotice notice);
}