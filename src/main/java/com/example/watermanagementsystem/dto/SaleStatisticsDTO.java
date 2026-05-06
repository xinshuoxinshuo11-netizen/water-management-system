package com.example.watermanagementsystem.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SaleStatisticsDTO {
    private LocalDate date;
    private BigDecimal totalSalesAmount;
    private Integer totalSalesQuantity;
    private Integer totalOrderCount;
    private BigDecimal averageOrderAmount;
    private BigDecimal maxOrderAmount;
    private BigDecimal minOrderAmount;

    // 构造函数
    public SaleStatisticsDTO() {}

    // Getter和Setter方法
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public BigDecimal getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(BigDecimal totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public Integer getTotalSalesQuantity() {
        return totalSalesQuantity;
    }

    public void setTotalSalesQuantity(Integer totalSalesQuantity) {
        this.totalSalesQuantity = totalSalesQuantity;
    }

    public Integer getTotalOrderCount() {
        return totalOrderCount;
    }

    public void setTotalOrderCount(Integer totalOrderCount) {
        this.totalOrderCount = totalOrderCount;
    }

    public BigDecimal getAverageOrderAmount() {
        return averageOrderAmount;
    }

    public void setAverageOrderAmount(BigDecimal averageOrderAmount) {
        this.averageOrderAmount = averageOrderAmount;
    }

    public BigDecimal getMaxOrderAmount() {
        return maxOrderAmount;
    }

    public void setMaxOrderAmount(BigDecimal maxOrderAmount) {
        this.maxOrderAmount = maxOrderAmount;
    }

    public BigDecimal getMinOrderAmount() {
        return minOrderAmount;
    }

    public void setMinOrderAmount(BigDecimal minOrderAmount) {
        this.minOrderAmount = minOrderAmount;
    }
}