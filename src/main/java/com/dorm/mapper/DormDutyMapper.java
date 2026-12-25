package com.dorm.mapper;

import com.dorm.entity.DormDuty;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DormDutyMapper {

    List<DormDuty> selectByDormId(@Param("dormId") Integer dormId);

    DormDuty selectById(@Param("id") Integer id);

    // 一天只允许一条排班，新增和换班都要先查这个
    DormDuty selectByDate(@Param("dormId") Integer dormId, @Param("dutyDate") String dutyDate);

    int insert(DormDuty duty);

    // 一次生成多天排班
    int batchInsert(@Param("list") List<DormDuty> list);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status, @Param("finishTime") String finishTime);

    // 换班：改写实际值日人、保留原始值日人、记录换班说明
    int updateSwap(DormDuty duty);

    int deleteById(@Param("id") Integer id);
}