package com.dorm.service.impl;

import com.dorm.entity.DormGoods;
import com.dorm.mapper.DormGoodsMapper;
import com.dorm.service.DormGoodsService;
import com.dorm.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DormGoodsServiceImpl implements DormGoodsService {

    @Autowired
    private DormGoodsMapper dormGoodsMapper;

    @Override
    public List<DormGoods> list(Integer dormId) {
        return dormGoodsMapper.selectByDormId(dormId);
    }

    @Override
    public void add(DormGoods goods) {
        if (goods.getName() == null || goods.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("物资名称不能为空");
        }
        if (goods.getNum() == null || goods.getNum() <= 0) {
            throw new IllegalArgumentException("数量必须大于 0");
        }
        if (goods.getCreateTime() == null || goods.getCreateTime().trim().isEmpty()) {
            goods.setCreateTime(DateTimeUtil.today());
        }
        dormGoodsMapper.insert(goods);
    }

    @Override
    public void update(DormGoods goods) {
        dormGoodsMapper.update(goods);
    }

    @Override
    public void remove(Integer id) {
        dormGoodsMapper.deleteById(id);
    }
}