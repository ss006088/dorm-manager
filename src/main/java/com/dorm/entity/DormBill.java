package com.dorm.entity;

import java.math.BigDecimal;

/**
 * 宿舍公共开销账单，一条记录就是一次 AA 分摊。
 * 字段与数据库列一一对应，MyBatis 按驼峰规则自动映射。
 */
public class DormBill {
    // 主键
    private Integer id;

    // 所属宿舍
    private Integer dormId;

    // 开支项目，如洗衣液
    private String name;

    // 分类：日用品/水电/维修等
    private String category;

    // 本笔金额（元）
    private BigDecimal money;

    // 垫付人姓名
    private String payer;

    // 参与分摊人数
    private Integer splitCount;

    // 发生日期 yyyy-MM-dd
    private String billDate;

    // 备注
    private String remark;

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getMoney() {
        return money;
    }

    public void setMoney(BigDecimal money) {
        this.money = money;
    }

    public String getPayer() {
        return payer;
    }

    public void setPayer(String payer) {
        this.payer = payer;
    }

    public Integer getSplitCount() {
        return splitCount;
    }

    public void setSplitCount(Integer splitCount) {
        this.splitCount = splitCount;
    }

    public String getBillDate() {
        return billDate;
    }

    public void setBillDate(String billDate) {
        this.billDate = billDate;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

}
