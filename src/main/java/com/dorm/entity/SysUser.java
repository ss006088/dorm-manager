package com.dorm.entity;

/**
 * 登录账号，一个宿舍共享一个账号并绑定 dormId。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class SysUser {
    // 主键
    private Integer id;

    // 登录账号
    private String username;

    // 登录密码
    private String password;

    // 绑定宿舍编号
    private Integer dormId;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Integer getDormId() {
        return dormId;
    }

    public void setDormId(Integer dormId) {
        this.dormId = dormId;
    }

}
