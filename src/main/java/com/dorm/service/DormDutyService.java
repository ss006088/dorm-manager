package com.dorm.service;

import com.dorm.entity.DormDuty;

import java.util.List;
import java.util.Map;

public interface DormDutyService {

    List<DormDuty> list(Integer dormId);

    // 自动排班：欠班多、做得少的人优先，跳过已有排班的日期
    List<DormDuty> plan(Integer dormId, int days);

    void add(DormDuty duty);

    void done(Integer id);

    // 换班 / 代班：记录原始值日人与换班原因，便于事后还班
    DormDuty swap(Integer id, String toUser, String reason);

    void remove(Integer id);

    // 每人的总班次、已完成、欠班（被代过）、代班（帮别人做过）
    List<Map<String, Object>> stats(Integer dormId);
}