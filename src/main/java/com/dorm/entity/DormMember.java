package com.dorm.entity;

/**
 * 宿舍成员档案，account 同时是登录账号。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormMember {
    // 主键
    private Integer id;

    // 所属宿舍
    private Integer dormId;

    // 姓名
    private String name;

    // 登录账号
    private String account;

    // 学号
    private String studentNo;

    // 专业
    private String major;

    // 床位号
    private String bedNo;

    // 性别
    private String gender;

    // 角色：舍长/成员
    private String role;

    // 邮箱
    private String email;

    // 手机号
    private String phone;

    // 入住日期 yyyy-MM-dd
    private String joinTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getDormId() {
        return dormId;
    }

    public void setDormId(Integer dormId) {
        this.dormId = dormId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public void setStudentNo(String studentNo) {
        this.studentNo = studentNo;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }

    public String getBedNo() {
        return bedNo;
    }

    public void setBedNo(String bedNo) {
        this.bedNo = bedNo;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getJoinTime() {
        return joinTime;
    }

    public void setJoinTime(String joinTime) {
        this.joinTime = joinTime;
    }

}
