package com.dorm.service.impl;

import com.dorm.entity.DormInfo;
import com.dorm.entity.DormMember;
import com.dorm.mapper.DormInfoMapper;
import com.dorm.mapper.DormMemberMapper;
import com.dorm.service.DormMemberService;
import com.dorm.util.DateTimeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DormMemberServiceImpl implements DormMemberService {

    @Autowired
    private DormMemberMapper dormMemberMapper;

    @Autowired
    private DormInfoMapper dormInfoMapper;

    @Override
    public List<DormMember> list(Integer dormId) {
        return dormMemberMapper.selectByDormId(dormId);
    }

    @Override
    public DormMember findByAccount(String account) {
        return dormMemberMapper.selectByAccount(account);
    }

    @Override
    public void add(DormMember member) {
        if (member.getDormId() == null) {
            throw new IllegalArgumentException("缺少宿舍编号");
        }
        if (member.getName() == null || member.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("成员姓名不能为空");
        }
        // 人数上限来自 dorm_info，默认 6 人，超了就拦住
        DormInfo dorm = dormInfoMapper.selectById(member.getDormId());
        int max = dorm != null && dorm.getMaxCount() != null ? dorm.getMaxCount() : 6;
        if (dormMemberMapper.countByDormId(member.getDormId()) >= max) {
            throw new IllegalArgumentException("本宿舍已满 " + max + " 人，无法继续添加");
        }
        if (member.getAccount() == null || member.getAccount().trim().isEmpty()) {
            member.setAccount(member.getStudentNo());
        }
        if (member.getRole() == null || member.getRole().trim().isEmpty()) {
            member.setRole("成员");
        }
        if (member.getJoinTime() == null || member.getJoinTime().trim().isEmpty()) {
            member.setJoinTime(DateTimeUtil.today());
        }
        dormMemberMapper.insert(member);
    }

    @Override
    public void update(DormMember member) {
        dormMemberMapper.update(member);
    }

    @Override
    public void remove(Integer id) {
        dormMemberMapper.deleteById(id);
    }
}