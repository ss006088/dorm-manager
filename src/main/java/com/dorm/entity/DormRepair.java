package com.dorm.entity;

/**
 * 报修单，含系统自动分派的受理方与响应时限。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormRepair {
    // 主键
    private Integer id;

    // 所属宿舍
    private Integer dormId;

    // 故障标题
    private String title;

    // 类型：水电/电器/门窗/家具/网络/其他
    private String type;

    // 故障描述
    private String content;

    // 报修人
    private String submitUser;

    // 提交时间 yyyy-MM-dd HH:mm
    private String submitTime;

    // 0 待处理 1 处理中 2 已完工
    private Integer status;

    // 实际处理人
    private String handler;

    // 系统分派的受理方
    private String assignee;

    // 承诺响应时限 yyyy-MM-dd HH:mm
    private String expectTime;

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSubmitUser() {
        return submitUser;
    }

    public void setSubmitUser(String submitUser) {
        this.submitUser = submitUser;
    }

    public String getSubmitTime() {
        return submitTime;
    }

    public void setSubmitTime(String submitTime) {
        this.submitTime = submitTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }

    public String getExpectTime() {
        return expectTime;
    }

    public void setExpectTime(String expectTime) {
        this.expectTime = expectTime;
    }

}
