package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.PurchaseRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseRecordRepository extends JpaRepository<PurchaseRecord, Long> {

    /**
     * 根据产品ID查找采购记录
     * @param productId 产品ID
     * @return 采购记录列表
     */
    @Query("SELECT p FROM PurchaseRecord p WHERE p.product.id = :productId")
    List<PurchaseRecord> findByProductId(@Param("productId") Long productId);

    /**
     * 根据供应商名称查找采购记录
     * @param supplierName 供应商名称
     * @return 采购记录列表
     */
    List<PurchaseRecord> findBySupplierNameContaining(String supplierName);

    /**
     * 根据采购日期范围查找采购记录
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 采购记录列表
     */
    @Query("SELECT p FROM PurchaseRecord p WHERE p.purchaseDate BETWEEN :startDate AND :endDate")
    List<PurchaseRecord> findByPurchaseDateBetween(@Param("startDate") String startDate,
                                                   @Param("endDate") String endDate);

    // 在现有的PurchaseRecordRepository中添加以下方法：

    // 按供应商ID查询
    List<PurchaseRecord> findBySupplierId(Long supplierId);

    // 按供应商和产品查询
    @Query("SELECT p FROM PurchaseRecord p WHERE " +
            "(:supplierId IS NULL OR p.supplier.id = :supplierId) AND " +
            "(:productId IS NULL OR p.product.id = :productId)")
    List<PurchaseRecord> findBySupplierAndProduct(@Param("supplierId") Long supplierId,
                                                  @Param("productId") Long productId);

    // 统计供应商采购金额
    @Query("SELECT p.supplier.id, s.name, SUM(p.totalAmount), COUNT(p) " +
            "FROM PurchaseRecord p JOIN p.supplier s " +
            "WHERE p.purchaseDate BETWEEN :startDate AND :endDate " +
            "GROUP BY p.supplier.id, s.name " +
            "ORDER BY SUM(p.totalAmount) DESC")
    List<Object[]> getSupplierPurchaseSummary(@Param("startDate") String startDate,
                                              @Param("endDate") String endDate);
}