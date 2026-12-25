package com.dorm.service;

import com.dorm.entity.SysUser;

public interface SysUserService {

    // 校验账号密码，成功返回用户，失败返回 null
    SysUser login(String username, String password);
}