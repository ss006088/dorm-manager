package com.dorm.entity;

/**
 * 值日排班，含换班前后的责任人与换班说明。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormDuty {
    // 主键
    private Integer id;

    // 所属宿舍
    private Integer dormId;

    // 值日日期 yyyy-MM-dd
    private String dutyDate;

    // 当前实际值日人
    private String userName;

    // 原始值日人（换班后用于还班统计）
    private String originUser;

    // 换班说明与流水
    private String swapReason;

    // 值日任务
    private String tasks;

    // 0 待完成 1 已完成
    private Integer status;

    // 完成时间 yyyy-MM-dd HH:mm
    private String finishTime;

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

    public String getDutyDate() {
        return dutyDate;
    }

    public void setDutyDate(String dutyDate) {
        this.dutyDate = dutyDate;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getOriginUser() {
        return originUser;
    }

    public void setOriginUser(String originUser) {
        this.originUser = originUser;
    }

    public String getSwapReason() {
        return swapReason;
    }

    public void setSwapReason(String swapReason) {
        this.swapReason = swapReason;
    }

    public String getTasks() {
        return tasks;
    }

    public void setTasks(String tasks) {
        this.tasks = tasks;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(String finishTime) {
        this.finishTime = finishTime;
    }

}
