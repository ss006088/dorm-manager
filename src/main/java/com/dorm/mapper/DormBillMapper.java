package com.dorm.mapper;

import com.dorm.entity.DormBill;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DormBillMapper {

    List<DormBill> selectByDormId(@Param("dormId") Integer dormId);

    int insert(DormBill bill);

    int update(DormBill bill);

    int deleteById(@Param("id") Integer id);
}