package com.dorm.mapper;

import com.dorm.entity.DormRepair;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DormRepairMapper {

    List<DormRepair> selectByDormId(@Param("dormId") Integer dormId);

    DormRepair selectById(@Param("id") Integer id);

    int insert(DormRepair repair);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status, @Param("handler") String handler);

    int deleteById(@Param("id") Integer id);
}