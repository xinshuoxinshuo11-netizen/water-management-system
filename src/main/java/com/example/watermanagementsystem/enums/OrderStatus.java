package com.example.watermanagementsystem.enums;

public enum OrderStatus {
    PENDING("待处理", "badge bg-warning"),
    PROCESSING("处理中", "badge bg-info"),
    SHIPPED("已发货", "badge bg-primary"),
    DELIVERED("已送达", "badge bg-success"),
    COMPLETED("已完成", "badge bg-success"),
    CANCELLED("已取消", "badge bg-secondary"),
    RETURNED("已退货", "badge bg-danger");

    private final String description;
    private final String badgeColor;

    OrderStatus(String description, String badgeColor) {
        this.description = description;
        this.badgeColor = badgeColor;
    }

    public String getDescription() {
        return description;
    }

    public String getBadgeColor() {
        return badgeColor;
    }
}