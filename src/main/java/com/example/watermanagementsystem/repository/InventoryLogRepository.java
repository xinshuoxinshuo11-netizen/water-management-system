package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.InventoryLog;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;  // 正确的导入

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {
    // 按产品ID查询库存记录
    List<InventoryLog> findByProductIdOrderByCreateTimeDesc(Long productId);

    // 按操作类型查询
    List<InventoryLog> findByLogTypeOrderByCreateTimeDesc(String logType);

    // 按操作员查询
    List<InventoryLog> findByOperatorOrderByCreateTimeDesc(String operator);

    // 按产品和操作类型查询
    List<InventoryLog> findByProductIdAndLogTypeOrderByCreateTimeDesc(Long productId, String logType);

    // 按时间范围查询
    @Query("SELECT il FROM InventoryLog il WHERE il.createTime BETWEEN :startTime AND :endTime ORDER BY il.createTime DESC")
    List<InventoryLog> findByCreateTimeBetween(@Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);

    // 按产品和时间范围查询
    @Query("SELECT il FROM InventoryLog il WHERE il.product.id = :productId " +
            "AND il.createTime BETWEEN :startTime AND :endTime " +
            "ORDER BY il.createTime DESC")
    List<InventoryLog> findByProductAndCreateTimeBetween(@Param("productId") Long productId,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime);

    // 获取某个产品的最新库存记录 - 使用 Pageable 参数，返回 Page 类型
    @Query("SELECT il FROM InventoryLog il WHERE il.product.id = :productId " +
            "ORDER BY il.createTime DESC")
    Page<InventoryLog> findLatestByProductId(@Param("productId") Long productId, Pageable pageable);

    // 获取某个产品的最新库存记录 - 使用 Spring Data JPA 方法命名约定
    Optional<InventoryLog> findFirstByProductIdOrderByCreateTimeDesc(Long productId);

    // 统计某个产品的库存变化总和
    @Query("SELECT SUM(il.quantityChange) FROM InventoryLog il WHERE il.product.id = :productId")
    Integer sumQuantityChangeByProductId(@Param("productId") Long productId);

    // 按关联单据查询
    @Query("SELECT il FROM InventoryLog il WHERE il.referenceType = :referenceType " +
            "AND il.referenceId = :referenceId ORDER BY il.createTime DESC")
    List<InventoryLog> findByReference(@Param("referenceType") String referenceType,
                                       @Param("referenceId") Long referenceId);

    // 获取库存操作统计（按类型分组）
    @Query("SELECT il.logType, COUNT(il), SUM(il.quantityChange) " +
            "FROM InventoryLog il WHERE il.product.id = :productId " +
            "GROUP BY il.logType")
    List<Object[]> getInventoryStatisticsByProduct(@Param("productId") Long productId);
}