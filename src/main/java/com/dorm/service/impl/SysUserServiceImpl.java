package com.dorm.service.impl;

import com.dorm.entity.SysUser;
import com.dorm.mapper.SysUserMapper;
import com.dorm.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public SysUser login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        SysUser user = sysUserMapper.selectByUsername(username.trim());
        if (user == null || !password.equals(user.getPassword())) {
            return null;
        }
        return user;
    }
}