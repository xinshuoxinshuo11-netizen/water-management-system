package com.example.watermanagementsystem.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchase_record")//指定映射的数据库表名为 purchase_record（采购记录表）
public class PurchaseRecord {
    // 在PurchaseRecord实体类中添加
    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    // 添加getter和setter
    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;//采购记录ID

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private WaterProduct product;//表示多笔采购记录对应一个产品

    @Column(name = "purchase_quantity", nullable = false)
    private Integer purchaseQuantity;//采购数量

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;//单价

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;//总金额

    @Column(name = "supplier_name")
    private String supplierName;//供应商名称

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;//采购日期

    private String operator;//操作员

    private String remark;//备注

    //创建时间
    @Column(name = "create_time")
    private LocalDateTime createTime;

    // 必须有无参构造函数
    public PurchaseRecord() {
    }

    // Getter 和 Setter 方法 - 确保所有 getter 都存在
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public WaterProduct getProduct() {
        return product;
    }

    public void setProduct(WaterProduct product) {
        this.product = product;
    }

    public Integer getPurchaseQuantity() {
        return purchaseQuantity;
    }

    public void setPurchaseQuantity(Integer purchaseQuantity) {
        this.purchaseQuantity = purchaseQuantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    public void calculateTotalAmount() {
        if (this.unitPrice != null && this.purchaseQuantity != null) {
            this.totalAmount = this.unitPrice.multiply(BigDecimal.valueOf(this.purchaseQuantity));
        } else {
            this.totalAmount = BigDecimal.ZERO;
        }
    }
}