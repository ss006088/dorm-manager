package com.dorm.mapper;

import com.dorm.entity.DormMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DormMemberMapper {

    // 按宿舍查询成员，按床位号排序
    List<DormMember> selectByDormId(@Param("dormId") Integer dormId);

    // 按登录账号反查成员，登录时用来定位"我是谁"
    DormMember selectByAccount(@Param("account") String account);

    // 统计当前人数，新增成员前校验是否满员
    int countByDormId(@Param("dormId") Integer dormId);

    int insert(DormMember member);

    int update(DormMember member);

    int deleteById(@Param("id") Integer id);
}