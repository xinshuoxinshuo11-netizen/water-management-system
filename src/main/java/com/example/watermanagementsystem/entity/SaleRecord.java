package com.example.watermanagementsystem.entity;

import com.example.watermanagementsystem.enums.OrderStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "sale_record")
public class SaleRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //销售单号（核心标识）
    @Column(name = "sale_no", unique = true, nullable = false)
    private String saleNo;

    //关联产品
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private WaterProduct product;

    //关联客户
    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    //客户姓名备份（重要设计）
    @Column(name = "customer_name_backup", length = 100)
    private String customerNameBackup;

    //销售数量
    @Column(name = "sale_quantity", nullable = false)
    private Integer saleQuantity;

    //单价
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    //总金额
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    //订单状态（使用枚举）
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus = OrderStatus.PENDING;

    //日期字段
    //销售日期
    @Column(name = "sale_date", nullable = false)
    private LocalDate saleDate;

    //配送日期
    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    //配送信息
    //配送地址
    @Column(name = "delivery_address", length = 500)
    private String deliveryAddress;

    //配送人员
    @Column(name = "delivery_person", length = 50)
    private String deliveryPerson;

    //配送电话
    @Column(name = "delivery_phone", length = 20)
    private String deliveryPhone;

    //操作员
    @Column(name = "operator", length = 50)
    private String operator;

    // 备注
    @Column(name = "remark", length = 500)
    private String remark;

    // 创建时间
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "complete_time")
    private LocalDateTime completeTime;

    // 构造函数
    public SaleRecord() {
        this.saleNo = "XS" + System.currentTimeMillis();
        this.createTime = LocalDateTime.now();
        this.orderStatus = OrderStatus.PENDING;
    }

    // Getter和Setter方法
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSaleNo() { return saleNo; }
    public void setSaleNo(String saleNo) { this.saleNo = saleNo; }
    public WaterProduct getProduct() { return product; }
    public void setProduct(WaterProduct product) { this.product = product; }
    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null) {
            this.customerNameBackup = customer.getName();
        }
    }
    public String getCustomerNameBackup() {
        return customerNameBackup;
    }
    public void setCustomerNameBackup(String customerNameBackup) {
        this.customerNameBackup = customerNameBackup;
    }
    public Integer getSaleQuantity() { return saleQuantity; }
    public void setSaleQuantity(Integer saleQuantity) { this.saleQuantity = saleQuantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public OrderStatus getOrderStatus() { return orderStatus; }
    public void setOrderStatus(OrderStatus orderStatus) {
        this.orderStatus = orderStatus;
        if (orderStatus == OrderStatus.COMPLETED && completeTime == null) {
            this.completeTime = LocalDateTime.now();
        }
    }
    public LocalDate getSaleDate() { return saleDate; }
    public void setSaleDate(LocalDate saleDate) { this.saleDate = saleDate; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public String getDeliveryPerson() { return deliveryPerson; }
    public void setDeliveryPerson(String deliveryPerson) { this.deliveryPerson = deliveryPerson; }
    public String getDeliveryPhone() { return deliveryPhone; }
    public void setDeliveryPhone(String deliveryPhone) { this.deliveryPhone = deliveryPhone; }
    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getCompleteTime() { return completeTime; }
    public void setCompleteTime(LocalDateTime completeTime) { this.completeTime = completeTime; }
}