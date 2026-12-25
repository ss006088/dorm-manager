package com.dorm.mapper;

import com.dorm.entity.DormInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DormInfoMapper {

    DormInfo selectById(@Param("id") Integer id);
}