package com.dorm.service;

import com.dorm.entity.DormMember;

import java.util.List;

public interface DormMemberService {

    List<DormMember> list(Integer dormId);

    DormMember findByAccount(String account);

    void add(DormMember member);

    void update(DormMember member);

    void remove(Integer id);
}