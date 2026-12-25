package com.dorm.controller;

import com.dorm.common.Result;
import com.dorm.entity.DormInfo;
import com.dorm.entity.DormMember;
import com.dorm.entity.SysUser;
import com.dorm.service.DormInfoService;
import com.dorm.service.DormMemberService;
import com.dorm.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DormMemberService dormMemberService;

    @Autowired
    private DormInfoService dormInfoService;

    /**
     * 登录：除了校验账号密码，还要带回"我是谁、什么角色、哪个宿舍、宿舍上限"，
     * 前端首页的欢迎语、权限控制和人数上限都靠这几个字段，少一个就会出现 undefined。
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()
                || user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.fail(400, "请输入账号和密码");
        }
        SysUser u = sysUserService.login(user.getUsername(), user.getPassword());
        if (u == null) {
            return Result.fail(401, "账号或密码不正确");
        }

        Map<String, Object> profile = new LinkedHashMap<String, Object>();
        profile.put("id", u.getId());
        profile.put("username", u.getUsername());
        profile.put("dormId", u.getDormId());

        // 账号可能等于成员账号，也可能等于姓名，两种都认
        List<DormMember> members = dormMemberService.list(u.getDormId());
        String memberName = u.getUsername();
        String role = "成员";
        for (DormMember m : members) {
            if (u.getUsername().equals(m.getAccount()) || u.getUsername().equals(m.getName())) {
                memberName = m.getName();
                role = m.getRole() != null && !m.getRole().trim().isEmpty() ? m.getRole() : "成员";
                break;
            }
        }
        profile.put("memberName", memberName);
        profile.put("role", role);

        DormInfo dorm = dormInfoService.getById(u.getDormId());
        profile.put("dormName", dorm == null ? "" : dorm.getDormName());
        profile.put("maxCount", dorm == null ? 6 : dorm.getMaxCount());
        return Result.success(profile);
    }
}