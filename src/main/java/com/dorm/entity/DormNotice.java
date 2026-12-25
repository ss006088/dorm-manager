package com.dorm.entity;

/**
 * 宿舍公告。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormNotice {
    // 主键
    private Integer id;

    // 所属宿舍
    private Integer dormId;

    // 公告内容
    private String title;

    // 发布时间 yyyy-MM-dd HH:mm
    private String time;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

}
