package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.entity.WaterProduct;
import java.util.List;

public interface WaterProductService {

    WaterProduct addProduct(WaterProduct product);

    WaterProduct updateProduct(Long id, WaterProduct product);

    boolean deleteProduct(Long id);

    WaterProduct getProductById(Long id);

    WaterProduct getProductByCode(String productCode);

    List<WaterProduct> getAllProducts();

    List<WaterProduct> searchProducts(String productCode, String productName, String brand);

    List<WaterProduct> getLowStockProducts();
    void updateStock(Long productId, int quantityChange);
    // 核心修改：返回void，抛出运行时异常（替代原boolean返回）


}