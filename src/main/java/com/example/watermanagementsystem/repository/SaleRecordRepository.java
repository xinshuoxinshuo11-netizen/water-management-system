package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SaleRecordRepository extends JpaRepository<SaleRecord, Long> {

    SaleRecord findBySaleNo(String saleNo);
    @Query("SELECT s FROM SaleRecord s WHERE s.product.id = :productId AND s.orderStatus NOT IN :excludedStatuses")
    List<SaleRecord> findByProductIdExcludingStatus(@Param("productId") Long productId,
                                                    @Param("excludedStatuses") List<OrderStatus> excludedStatuses);

    @Query("SELECT s FROM SaleRecord s WHERE s.product.id = :productId")
    List<SaleRecord> findByProductId(@Param("productId") Long productId);

    @Query("SELECT s FROM SaleRecord s WHERE s.customer.id = :customerId")
    List<SaleRecord> findByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT s FROM SaleRecord s WHERE s.saleDate BETWEEN :startDate AND :endDate")
    List<SaleRecord> findBySaleDateBetween(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    List<SaleRecord> findByOrderStatus(OrderStatus orderStatus);

    @Query("SELECT s FROM SaleRecord s WHERE s.orderStatus = :status AND s.saleDate BETWEEN :startDate AND :endDate")
    List<SaleRecord> findByStatusAndDateRange(@Param("status") OrderStatus status,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT s FROM SaleRecord s WHERE " +
            "(:customerName IS NULL OR s.customerNameBackup LIKE %:customerName%) AND " +
            "(:productId IS NULL OR s.product.id = :productId) AND " +
            "(:status IS NULL OR s.orderStatus = :status) AND " +
            "(:startDate IS NULL OR s.saleDate >= :startDate) AND " +
            "(:endDate IS NULL OR s.saleDate <= :endDate)")
    List<SaleRecord> searchSales(@Param("customerName") String customerName,
                                 @Param("productId") Long productId,
                                 @Param("status") OrderStatus status,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate);


    @Query(value = "SELECT " +
            "DATE(s.sale_date) as date, " +
            "COUNT(*) as orderCount, " +
            "SUM(s.sale_quantity) as totalQuantity, " +
            "SUM(s.total_amount) as totalAmount " +
            "FROM sale_record s " +
            "WHERE s.sale_date BETWEEN :startDate AND :endDate " +
            "AND s.order_status != 'CANCELLED' " +
            "GROUP BY DATE(s.sale_date) " +
            "ORDER BY DATE(s.sale_date)", nativeQuery = true)
    List<Object[]> getDailySalesStatistics(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    @Query(value = "SELECT " +
            "s.product_id, " +
            "p.product_name, " +
            "p.product_code, " +
            "SUM(s.sale_quantity) as totalQuantity, " +
            "SUM(s.total_amount) as totalAmount " +
            "FROM sale_record s " +
            "JOIN water_product p ON s.product_id = p.id " +
            "WHERE s.sale_date BETWEEN :startDate AND :endDate " +
            "AND s.order_status != 'CANCELLED' " +
            "GROUP BY s.product_id, p.product_name, p.product_code " +
            "ORDER BY totalAmount DESC " +
            "LIMIT :limit", nativeQuery = true)
    List<Object[]> getProductSalesRank(@Param("startDate") LocalDate startDate,
                                       @Param("endDate") LocalDate endDate,
                                       @Param("limit") int limit);

    @Query(value = "SELECT " +
            "s.customer_id, " +
            "COALESCE(c.name, s.customer_name_backup) as customerName, " +
            "COUNT(*) as orderCount, " +
            "SUM(s.total_amount) as totalAmount " +
            "FROM sale_record s " +
            "LEFT JOIN customer c ON s.customer_id = c.id " +
            "WHERE s.sale_date BETWEEN :startDate AND :endDate " +
            "AND s.order_status != 'CANCELLED' " +
            "GROUP BY s.customer_id, c.name, s.customer_name_backup " +
            "HAVING totalAmount > 0 " +
            "ORDER BY totalAmount DESC " +
            "LIMIT :limit", nativeQuery = true)
    List<Object[]> getCustomerSalesRank(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate,
                                        @Param("limit") int limit);
}