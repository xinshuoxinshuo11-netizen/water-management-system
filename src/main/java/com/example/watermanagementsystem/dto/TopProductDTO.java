package com.example.watermanagementsystem.dto;

public class TopProductDTO {
    private Long productId;
    private String productName;
    private Integer salesCount;

    // 构造函数
    public TopProductDTO() {}

    public TopProductDTO(Long productId, String productName, Integer salesCount) {
        this.productId = productId;
        this.productName = productName;
        this.salesCount = salesCount;
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public Integer getSalesCount() { return salesCount; }
    public void setSalesCount(Integer salesCount) { this.salesCount = salesCount; }
}