package com.dorm.service;

import com.dorm.entity.DormGoods;

import java.util.List;

public interface DormGoodsService {

    List<DormGoods> list(Integer dormId);

    void add(DormGoods goods);

    void update(DormGoods goods);

    void remove(Integer id);
}