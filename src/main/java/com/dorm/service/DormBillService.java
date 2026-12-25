package com.dorm.service;

import com.dorm.entity.DormBill;

import java.util.List;
import java.util.Map;

public interface DormBillService {

    List<DormBill> list(Integer dormId);

    void add(DormBill bill);

    void update(DormBill bill);

    void remove(Integer id);

    // AA 结算：每人已付/应摊/净额，以及最少笔数的转账方案
    Map<String, Object> settlement(Integer dormId);

    // 一句话记账：从自然语言里抠金额和付款人
    Map<String, Object> parseText(String text, Integer dormId);
}