package com.dorm.mapper;

import com.dorm.entity.DormGoods;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DormGoodsMapper {

    List<DormGoods> selectByDormId(@Param("dormId") Integer dormId);

    int insert(DormGoods goods);

    int update(DormGoods goods);

    int deleteById(@Param("id") Integer id);
}