package com.example.watermanagementsystem.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
/*
id：主键，自增长

customerCode：客户编号，唯一且非空

name：客户名称，非空

phone：电话号码，唯一

address：地址

contactPerson：联系人

email：邮箱
*/
@Entity
@Table(name = "customer")//指定映射的数据库表名为 customer
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //客户编号字段
    @Column(name = "customer_code", unique = true, nullable = false)
    private String customerCode;

    //客户名称字段
    @Column(nullable = false)
    private String name;

    //电话号码字段
    @Column(unique = true)
    private String phone;

    //地址字段
    private String address;

    //联系人字段
    @Column(name = "contact_person")
    private String contactPerson;

    //邮箱字段
    @Column(name = "email")
    private String email;

    //客户类型字段
    @Column(name = "customer_type")
    private String customerType;

    //总购买金额字段
    @Column(name = "total_purchase_amount", precision = 10, scale = 2)
    private BigDecimal totalPurchaseAmount = BigDecimal.ZERO;

    //总购买次数字段
    @Column(name = "total_purchase_times")
    private Integer totalPurchaseTimes = 0;

    //积分字段
    private Integer points = 0;

    //备注字段
    @Column(length = 500)
    private String remark;

    //创建时间字段
    @Column(name = "create_time")
    private LocalDateTime createTime;

    //更新时间字段
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    public Customer() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    public Customer(String customerCode, String name, String phone) {
        this();
        this.customerCode = customerCode;
        this.name = name;
        this.phone = phone;
    }

    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getCustomerType() { return customerType; }
    public void setCustomerType(String customerType) { this.customerType = customerType; }
    public BigDecimal getTotalPurchaseAmount() { return totalPurchaseAmount; }
    public void setTotalPurchaseAmount(BigDecimal totalPurchaseAmount) { this.totalPurchaseAmount = totalPurchaseAmount; }
    public Integer getTotalPurchaseTimes() { return totalPurchaseTimes; }
    public void setTotalPurchaseTimes(Integer totalPurchaseTimes) { this.totalPurchaseTimes = totalPurchaseTimes; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }

    // 辅助方法 - 添加购买记录（订单完成时调用）
    public void addPurchase(BigDecimal amount) {
        this.totalPurchaseAmount = this.totalPurchaseAmount.add(amount);
        this.totalPurchaseTimes++;
        this.updateTime = LocalDateTime.now();

        // 计算积分：1元 = 1积分
        int pointsToAdd = amount.intValue();
        if (pointsToAdd > 0) {
            this.points += pointsToAdd;
        }
    }

    // 减少购买记录（取消订单时调用）
    public void removePurchase(BigDecimal amount) {
        this.totalPurchaseAmount = this.totalPurchaseAmount.subtract(amount);
        if (this.totalPurchaseTimes > 0) {
            this.totalPurchaseTimes--;
        }
        this.updateTime = LocalDateTime.now();

        // 扣除积分：1元 = 1积分
        int pointsToRemove = amount.intValue();
        if (pointsToRemove > 0 && this.points >= pointsToRemove) {
            this.points -= pointsToRemove;
        }
    }

    // 计算平均消费金额
    @Transient
    public BigDecimal getAverageAmount() {
        if (this.totalPurchaseTimes > 0) {
            return this.totalPurchaseAmount.divide(
                    BigDecimal.valueOf(this.totalPurchaseTimes), 2, BigDecimal.ROUND_HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}