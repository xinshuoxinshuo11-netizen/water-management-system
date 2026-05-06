package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.WaterProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WaterProductRepository extends JpaRepository<WaterProduct, Long> {

    // 按商品编号查询
    WaterProduct findByProductCode(String productCode);

    // 按商品名称模糊查询
    List<WaterProduct> findByProductNameContaining(String productName);

    // 按品牌查询
    List<WaterProduct> findByBrand(String brand);

    // 查询库存低于预警值的商品
    @Query("SELECT p FROM WaterProduct p WHERE p.stockQuantity <= p.minStock")
    List<WaterProduct> findLowStockProducts();

    // 综合查询
    @Query("SELECT p FROM WaterProduct p WHERE " +
            "(:productCode IS NULL OR p.productCode LIKE %:productCode%) AND " +
            "(:productName IS NULL OR p.productName LIKE %:productName%) AND " +
            "(:brand IS NULL OR p.brand LIKE %:brand%)")
    List<WaterProduct> searchProducts(@Param("productCode") String productCode,
                                      @Param("productName") String productName,
                                      @Param("brand") String brand);
}