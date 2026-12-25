package com.dorm.service;

import com.dorm.entity.DormRepair;

import java.util.List;

public interface DormRepairService {

    List<DormRepair> list(Integer dormId);

    // 新增报修时按故障类型自动分派受理方与响应时限
    DormRepair add(DormRepair repair);

    void handle(Integer id, Integer status, String handler);

    void remove(Integer id);
}