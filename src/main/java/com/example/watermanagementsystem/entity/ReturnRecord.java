package com.example.watermanagementsystem.entity;

import com.example.watermanagementsystem.enums.OrderStatus;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "return_record")//映射到数据库表 return_record
public class ReturnRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //退货单号（核心标识）
    @Column(name = "return_no", unique = true, nullable = false)
    private String returnNo;

    // 关联销售单（核心新增）
    @ManyToOne
    @JoinColumn(name = "sale_id")
    private SaleRecord saleRecord;

    // 关联产品（核心新增）
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private WaterProduct product;

    //退货数量
    @Column(name = "return_quantity", nullable = false)
    private Integer returnQuantity;

    //价格信息
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    //退货金额
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    //退货日期
    @Column(name = "return_date", nullable = false)
    private LocalDate returnDate;

    //退货原因
    @Column(name = "reason", length = 500)
    private String reason;

    //操作员
    @Column(name = "operator", length = 50)
    private String operator;

    //备注
    @Column(name = "remark", length = 500)
    private String remark;

    //创建时间
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 构造函数
    public ReturnRecord() {
        this.returnNo = "RET" + System.currentTimeMillis();
        this.createTime = LocalDateTime.now();
    }

    // Getter & Setter 完整实现
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReturnNo() { return returnNo; }
    public void setReturnNo(String returnNo) { this.returnNo = returnNo; }

    // 核心新增：销售单关联
    public SaleRecord getSaleRecord() { return saleRecord; }
    public void setSaleRecord(SaleRecord saleRecord) { this.saleRecord = saleRecord; }

    public WaterProduct getProduct() { return product; }
    public void setProduct(WaterProduct product) { this.product = product; }

    public Integer getReturnQuantity() { return returnQuantity; }
    public void setReturnQuantity(Integer returnQuantity) { this.returnQuantity = returnQuantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getOperator() { return operator; }
    public void setOperator(String operator) { this.operator = operator; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}