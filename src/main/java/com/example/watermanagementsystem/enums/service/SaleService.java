package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.dto.ProductSalesRankDTO;
import com.example.watermanagementsystem.dto.SaleStatisticsDTO;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SaleService {

    // 基本CRUD操作
    SaleRecord addSale(SaleRecord saleRecord);
    SaleRecord updateSale(Long id, SaleRecord saleRecord);
    void deleteSale(Long id);
    SaleRecord getSaleById(Long id);
    SaleRecord getSaleByNo(String saleNo);
    List<SaleRecord> getAllSales();

    // 条件查询
    List<SaleRecord> getSalesByProductId(Long productId);
    List<SaleRecord> getSalesByCustomerId(Long customerId);
    List<SaleRecord> getSalesByDateRange(LocalDate startDate, LocalDate endDate);
    List<SaleRecord> getSalesByStatus(OrderStatus status);
    List<SaleRecord> searchSales(String customerName, Long productId, OrderStatus status,
                                 LocalDate startDate, LocalDate endDate);

    // 订单状态管理
    SaleRecord updateOrderStatus(Long saleId, OrderStatus newStatus, String operator);
    SaleRecord processOrder(Long saleId, String operator);
    SaleRecord shipOrder(Long saleId, LocalDate deliveryDate, String deliveryPerson,
                         String deliveryPhone, String deliveryAddress, String operator);
    SaleRecord completeOrder(Long saleId, String operator);
    SaleRecord cancelOrder(Long saleId, String reason, String operator);

    // 统计功能
    BigDecimal getTodaySalesTotal();
    SaleStatisticsDTO getSaleStatistics(LocalDate startDate, LocalDate endDate);
    List<ProductSalesRankDTO> getProductSalesRank(LocalDate startDate, LocalDate endDate, int limit);
    List<Map<String, Object>> getCustomerSalesRank(LocalDate startDate, LocalDate endDate, int limit);
    List<Map<String, Object>> getDailySalesTrend(LocalDate startDate, LocalDate endDate);

    // 库存验证
    boolean validateStock(Long productId, Integer quantity, Long excludeSaleId);

    // 价格验证
    boolean validatePrice(Long productId, BigDecimal unitPrice);
}