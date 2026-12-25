package com.dorm.entity;

/**
 * 宿舍基础信息，控制宿舍名称与人数上限。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormInfo {
    // 主键，与登录账号的宿舍编号一致
    private Integer id;

    // 宿舍名称
    private String dormName;

    // 人数上限
    private Integer maxCount;

    // 创建时间
    private String createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDormName() {
        return dormName;
    }

    public void setDormName(String dormName) {
        this.dormName = dormName;
    }

    public Integer getMaxCount() {
        return maxCount;
    }

    public void setMaxCount(Integer maxCount) {
        this.maxCount = maxCount;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

}
