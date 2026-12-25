package com.dorm.mapper;

import com.dorm.entity.DormNotice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface DormNoticeMapper {

    List<DormNotice> selectByDormId(@Param("dormId") Integer dormId);

    int insert(DormNotice notice);
}