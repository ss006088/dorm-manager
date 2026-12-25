package com.dorm.entity;

/**
 * 宿舍公共物资台账。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormGoods {
    // 主键
    private Integer id;

    // 所属宿舍
    private Integer dormId;

    // 物资名称
    private String name;

    // 当前数量
    private Integer num;

    // 规格
    private String spec;

    // 存放位置
    private String location;

    // 备注
    private String remark;

    // 入库日期 yyyy-MM-dd
    private String createTime;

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

    public Integer getNum() {
        return num;
    }

    public void setNum(Integer num) {
        this.num = num;
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

}
