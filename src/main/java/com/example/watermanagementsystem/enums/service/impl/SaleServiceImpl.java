package com.example.watermanagementsystem.enums.service.impl;

import com.example.watermanagementsystem.dto.ProductSalesRankDTO;
import com.example.watermanagementsystem.dto.SaleStatisticsDTO;
import com.example.watermanagementsystem.entity.Customer;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.entity.WaterProduct;
import com.example.watermanagementsystem.enums.OrderStatus;
import com.example.watermanagementsystem.repository.CustomerRepository;
import com.example.watermanagementsystem.repository.SaleRecordRepository;
import com.example.watermanagementsystem.enums.service.CustomerService;
import com.example.watermanagementsystem.enums.service.SaleService;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SaleServiceImpl implements SaleService {


    private static final Logger log = LoggerFactory.getLogger(SaleServiceImpl.class);

    @Autowired
    private SaleRecordRepository saleRecordRepository;

    @Autowired
    private WaterProductService productService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    // =============== 修复：添加缺失的 updateSale 方法 ===============

    @Override
    @Transactional
    public SaleRecord updateSale(Long id, SaleRecord saleRecord) {
        try {
            SaleRecord existingSale = getSaleById(id);

            // 记录原始信息
            Long oldCustomerId = existingSale.getCustomer() != null ? existingSale.getCustomer().getId() : null;
            BigDecimal oldAmount = existingSale.getTotalAmount();
            Integer oldQuantity = existingSale.getSaleQuantity();
            Long oldProductId = existingSale.getProduct().getId();

            // 检查是否可以编辑
            if (existingSale.getOrderStatus() == OrderStatus.COMPLETED ||
                    existingSale.getOrderStatus() == OrderStatus.CANCELLED) {
                throw new RuntimeException("已完成或已取消的订单不可编辑");
            }

            // 验证新数据
            validateSaleRecord(saleRecord);

            // 如果产品发生变化，需要检查新产品的库存
            if (!oldProductId.equals(saleRecord.getProduct().getId())) {
                if (!validateStock(saleRecord.getProduct().getId(), saleRecord.getSaleQuantity(), id)) {
                    throw new RuntimeException("新产品库存不足！");
                }
                // 恢复旧产品库存
                productService.updateStock(oldProductId, oldQuantity);
            } else {
                // 同一产品，检查数量变化
                int quantityDiff = saleRecord.getSaleQuantity() - oldQuantity;
                if (quantityDiff > 0) {
                    if (!validateStock(saleRecord.getProduct().getId(), quantityDiff, id)) {
                        throw new RuntimeException("库存不足！");
                    }
                }
            }

            // 价格验证
            if (!validatePrice(saleRecord.getProduct().getId(), saleRecord.getUnitPrice())) {
                throw new RuntimeException("价格异常！");
            }

            // 更新字段
            existingSale.setProduct(saleRecord.getProduct());
            existingSale.setSaleQuantity(saleRecord.getSaleQuantity());
            existingSale.setUnitPrice(saleRecord.getUnitPrice());
            existingSale.setTotalAmount(
                    saleRecord.getUnitPrice().multiply(
                            BigDecimal.valueOf(saleRecord.getSaleQuantity())
                    )
            );
            existingSale.setCustomer(saleRecord.getCustomer());
            existingSale.setCustomerNameBackup(saleRecord.getCustomerNameBackup());
            existingSale.setSaleDate(saleRecord.getSaleDate());
            existingSale.setDeliveryAddress(saleRecord.getDeliveryAddress());
            existingSale.setDeliveryPerson(saleRecord.getDeliveryPerson());
            existingSale.setDeliveryPhone(saleRecord.getDeliveryPhone());
            existingSale.setOperator(saleRecord.getOperator());
            existingSale.setRemark(saleRecord.getRemark());

            // 调整库存
            int quantityDiff = saleRecord.getSaleQuantity() - oldQuantity;
            if (quantityDiff != 0) {
                productService.updateStock(saleRecord.getProduct().getId(), -quantityDiff);
            }

            // 更新客户统计
            Long newCustomerId = saleRecord.getCustomer() != null ? saleRecord.getCustomer().getId() : null;
            if (oldCustomerId != null && !oldCustomerId.equals(newCustomerId)) {
                // 客户发生变化，需要调整统计
                customerService.updateCustomerPurchaseStats(oldCustomerId, oldAmount.negate());
                if (newCustomerId != null) {
                    customerService.updateCustomerPurchaseStats(newCustomerId, existingSale.getTotalAmount());
                }
            } else if (quantityDiff != 0 && newCustomerId != null) {
                // 同一客户，数量变化
                BigDecimal amountDiff = saleRecord.getUnitPrice().multiply(BigDecimal.valueOf(quantityDiff));
                customerService.updateCustomerPurchaseStats(newCustomerId, amountDiff);
            }

            SaleRecord updatedRecord = saleRecordRepository.save(existingSale);
            log.info("销售记录更新成功，ID: {}，客户统计已更新", id);

            return updatedRecord;

        } catch (Exception e) {
            log.error("更新销售记录失败", e);
            throw new RuntimeException("更新销售记录失败: " + e.getMessage());
        }
    }

    // =============== 订单状态管理 ===============

    @Override
    @Transactional
    public SaleRecord updateOrderStatus(Long saleId, OrderStatus newStatus, String operator) {
        try {
            SaleRecord saleRecord = getSaleById(saleId);
            OrderStatus oldStatus = saleRecord.getOrderStatus();

            log.info("开始更新订单状态，订单ID: {}，原状态: {}，新状态: {}",
                    saleId, oldStatus, newStatus);

            // 验证状态转换是否合法
            validateStatusTransition(oldStatus, newStatus);

            // 处理状态变更前的客户统计逻辑
            handleCustomerStatsBeforeStatusChange(saleRecord, oldStatus, newStatus);

            // 更新状态
            saleRecord.setOrderStatus(newStatus);
            saleRecord.setOperator(operator);

            if (newStatus == OrderStatus.COMPLETED && saleRecord.getCompleteTime() == null) {
                saleRecord.setCompleteTime(LocalDateTime.now());
            }

            SaleRecord updated = saleRecordRepository.save(saleRecord);

            log.info("订单状态更新成功，ID: {}，原状态: {}，新状态: {}",
                    saleId, oldStatus, newStatus);

            // 处理状态变更后的客户统计逻辑
            handleCustomerStatsAfterStatusChange(updated, oldStatus, newStatus);

            return updated;

        } catch (Exception e) {
            log.error("更新订单状态失败", e);
            throw new RuntimeException("更新订单状态失败: " + e.getMessage());
        }
    }

    private void handleCustomerStatsBeforeStatusChange(SaleRecord saleRecord, OrderStatus oldStatus, OrderStatus newStatus) {
        if (saleRecord.getCustomer() == null) {
            return;
        }

        Long customerId = saleRecord.getCustomer().getId();
        BigDecimal amount = saleRecord.getTotalAmount();

        // 从已完成变为取消或退货：先减少统计
        if (oldStatus == OrderStatus.COMPLETED &&
                (newStatus == OrderStatus.CANCELLED || newStatus == OrderStatus.RETURNED)) {
            customerService.updateCustomerPurchaseStats(customerId, amount.negate());
            log.info("订单从已完成变为{}，减少客户统计，客户ID: {}，金额: {}",
                    newStatus, customerId, amount);
        }
    }

    private void handleCustomerStatsAfterStatusChange(SaleRecord saleRecord, OrderStatus oldStatus, OrderStatus newStatus) {
        if (saleRecord.getCustomer() == null) {
            return;
        }

        Long customerId = saleRecord.getCustomer().getId();
        BigDecimal amount = saleRecord.getTotalAmount();

        // 变为已完成状态：增加统计
        if (newStatus == OrderStatus.COMPLETED && oldStatus != OrderStatus.COMPLETED) {
            customerService.updateCustomerPurchaseStats(customerId, amount);
            log.info("订单变为已完成，增加客户统计，客户ID: {}，金额: {}", customerId, amount);
        }
    }

    @Override
    @Transactional
    public SaleRecord cancelOrder(Long saleId, String reason, String operator) {
        try {
            SaleRecord saleRecord = getSaleById(saleId);

            // 检查是否可以取消
            if (saleRecord.getOrderStatus() == OrderStatus.COMPLETED ||
                    saleRecord.getOrderStatus() == OrderStatus.CANCELLED) {
                throw new RuntimeException("该订单状态不可取消");
            }

            OrderStatus oldStatus = saleRecord.getOrderStatus();

            // 恢复库存
            productService.updateStock(
                    saleRecord.getProduct().getId(),
                    saleRecord.getSaleQuantity()
            );

            // 如果原来是已完成状态，减少客户统计
            if (oldStatus == OrderStatus.COMPLETED && saleRecord.getCustomer() != null) {
                customerService.updateCustomerPurchaseStats(
                        saleRecord.getCustomer().getId(),
                        saleRecord.getTotalAmount().negate()
                );
                log.info("取消已完成订单，减少客户统计，客户ID: {}，金额: {}",
                        saleRecord.getCustomer().getId(), saleRecord.getTotalAmount().negate());
            }

            // 更新状态
            saleRecord.setOrderStatus(OrderStatus.CANCELLED);
            saleRecord.setOperator(operator);
            saleRecord.setRemark((saleRecord.getRemark() != null ? saleRecord.getRemark() + "\n" : "") +
                    "取消原因: " + reason + " (操作员: " + operator + "，时间: " + LocalDateTime.now() + ")");

            SaleRecord updated = saleRecordRepository.save(saleRecord);

            log.info("订单取消成功，ID: {}，恢复库存: {}，客户统计已更新",
                    saleId, saleRecord.getSaleQuantity());

            return updated;

        } catch (Exception e) {
            log.error("取消订单失败", e);
            throw new RuntimeException("取消订单失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteSale(Long id) {
        try {
            SaleRecord saleRecord = getSaleById(id);

            // 检查是否可以删除
            if (saleRecord.getOrderStatus() == OrderStatus.COMPLETED ||
                    saleRecord.getOrderStatus() == OrderStatus.CANCELLED) {
                throw new RuntimeException("已完成或已取消的订单不可删除");
            }

            // 恢复库存
            productService.updateStock(
                    saleRecord.getProduct().getId(),
                    saleRecord.getSaleQuantity()
            );

            // 如果订单是已完成状态，减少客户统计
            if (saleRecord.getOrderStatus() == OrderStatus.COMPLETED && saleRecord.getCustomer() != null) {
                customerService.updateCustomerPurchaseStats(
                        saleRecord.getCustomer().getId(),
                        saleRecord.getTotalAmount().negate()
                );
                log.info("删除已完成订单，减少客户统计，客户ID: {}，金额: {}",
                        saleRecord.getCustomer().getId(), saleRecord.getTotalAmount().negate());
            }

            saleRecordRepository.deleteById(id);

            log.info("删除销售记录成功，ID: {}，恢复库存: {}，客户统计已更新",
                    id, saleRecord.getSaleQuantity());

        } catch (Exception e) {
            log.error("删除销售记录失败", e);
            throw new RuntimeException("删除销售记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SaleRecord addSale(SaleRecord saleRecord) {
        try {
            // 1. 基础校验
            validateSaleRecord(saleRecord);

            // 2. 库存验证
            if (!validateStock(saleRecord.getProduct().getId(), saleRecord.getSaleQuantity(), null)) {
                throw new RuntimeException("库存不足！");
            }

            // 3. 价格验证
            if (!validatePrice(saleRecord.getProduct().getId(), saleRecord.getUnitPrice())) {
                throw new RuntimeException("价格异常！");
            }

            // 4. 设置必要字段
            saleRecord.setCreateTime(LocalDateTime.now());
            saleRecord.setTotalAmount(
                    saleRecord.getUnitPrice().multiply(
                            BigDecimal.valueOf(saleRecord.getSaleQuantity())
                    )
            );

            // 5. 处理客户信息
            if (saleRecord.getCustomer() != null && saleRecord.getCustomer().getId() != null) {
                Customer customer = customerService.getCustomerById(saleRecord.getCustomer().getId());
                saleRecord.setCustomer(customer);
            }

            // 6. 先扣减库存
            productService.updateStock(saleRecord.getProduct().getId(), -saleRecord.getSaleQuantity());

            // 7. 再保存销售记录
            SaleRecord savedRecord = saleRecordRepository.save(saleRecord);

            // 8. 如果订单是已完成状态，立即更新客户购买统计
            if (savedRecord.getOrderStatus() == OrderStatus.COMPLETED && savedRecord.getCustomer() != null) {
                customerService.updateCustomerPurchaseStats(
                        savedRecord.getCustomer().getId(),
                        savedRecord.getTotalAmount()
                );
                log.info("新增已完成订单，增加客户统计，客户ID: {}，金额: {}",
                        savedRecord.getCustomer().getId(), savedRecord.getTotalAmount());
            }

            log.info("销售记录保存成功，单号: {}，产品: {}，数量: {}",
                    savedRecord.getSaleNo(),
                    savedRecord.getProduct().getProductName(),
                    savedRecord.getSaleQuantity());

            return savedRecord;

        } catch (Exception e) {
            log.error("新增销售记录失败", e);
            throw new RuntimeException("新增销售记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SaleRecord processOrder(Long saleId, String operator) {
        return updateOrderStatus(saleId, OrderStatus.PROCESSING, operator);
    }

    @Override
    @Transactional
    public SaleRecord shipOrder(Long saleId, LocalDate deliveryDate, String deliveryPerson,
                                String deliveryPhone, String deliveryAddress, String operator) {
        try {
            SaleRecord saleRecord = getSaleById(saleId);

            // 必须是处理中状态才能发货
            if (saleRecord.getOrderStatus() != OrderStatus.PROCESSING) {
                throw new RuntimeException("只有处理中的订单可以发货");
            }

            saleRecord.setOrderStatus(OrderStatus.SHIPPED);
            saleRecord.setDeliveryDate(deliveryDate);
            saleRecord.setDeliveryPerson(deliveryPerson);
            saleRecord.setDeliveryPhone(deliveryPhone);
            saleRecord.setDeliveryAddress(deliveryAddress);
            saleRecord.setOperator(operator);

            SaleRecord updated = saleRecordRepository.save(saleRecord);
            log.info("订单发货成功，ID: {}，发货日期: {}", saleId, deliveryDate);

            return updated;

        } catch (Exception e) {
            log.error("订单发货失败", e);
            throw new RuntimeException("订单发货失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public SaleRecord completeOrder(Long saleId, String operator) {
        return updateOrderStatus(saleId, OrderStatus.COMPLETED, operator);
    }

    private void validateSaleRecord(SaleRecord saleRecord) {
        if (saleRecord == null) {
            throw new RuntimeException("销售记录不能为空");
        }

        if (saleRecord.getProduct() == null || saleRecord.getProduct().getId() == null) {
            throw new RuntimeException("销售产品不能为空");
        }

        if (saleRecord.getSaleQuantity() == null || saleRecord.getSaleQuantity() <= 0) {
            throw new RuntimeException("销售数量必须大于0");
        }

        if (saleRecord.getUnitPrice() == null || saleRecord.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("销售单价必须大于0");
        }

        if (saleRecord.getSaleDate() == null) {
            saleRecord.setSaleDate(LocalDate.now());
        }
    }

    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // 定义允许的状态转换
        Map<OrderStatus, List<OrderStatus>> allowedTransitions = new HashMap<>();

        allowedTransitions.put(OrderStatus.PENDING, Arrays.asList(
                OrderStatus.PROCESSING, OrderStatus.CANCELLED
        ));

        allowedTransitions.put(OrderStatus.PROCESSING, Arrays.asList(
                OrderStatus.SHIPPED, OrderStatus.CANCELLED
        ));

        allowedTransitions.put(OrderStatus.SHIPPED, Arrays.asList(
                OrderStatus.DELIVERED, OrderStatus.COMPLETED, OrderStatus.RETURNED
        ));

        allowedTransitions.put(OrderStatus.DELIVERED, Arrays.asList(
                OrderStatus.COMPLETED, OrderStatus.RETURNED
        ));

        allowedTransitions.put(OrderStatus.COMPLETED, Collections.emptyList());
        allowedTransitions.put(OrderStatus.CANCELLED, Collections.emptyList());
        allowedTransitions.put(OrderStatus.RETURNED, Collections.emptyList());

        // 执行校验
        List<OrderStatus> allowed = allowedTransitions.get(currentStatus);
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new RuntimeException(
                    String.format("非法状态转换: %s → %s, 允许的转换: %s",
                            currentStatus.getDescription(),
                            newStatus.getDescription(),
                            allowed == null ? "无" :
                                    allowed.stream().map(OrderStatus::getDescription).collect(Collectors.joining(", ")))
            );
        }
    }

    @Override
    public boolean validateStock(Long productId, Integer quantity, Long excludeSaleId) {
        try {
            WaterProduct product = productService.getProductById(productId);
            int availableStock = product.getStockQuantity();

            List<OrderStatus> excludedStatuses = Arrays.asList(
                    OrderStatus.CANCELLED, OrderStatus.COMPLETED, OrderStatus.RETURNED
            );
            List<SaleRecord> pendingSales = saleRecordRepository.findByProductIdExcludingStatus(
                    productId, excludedStatuses
            );

            if (excludeSaleId != null) {
                pendingSales = pendingSales.stream()
                        .filter(s -> !s.getId().equals(excludeSaleId))
                        .collect(Collectors.toList());
            }

            int reservedStock = pendingSales.stream()
                    .mapToInt(SaleRecord::getSaleQuantity)
                    .sum();

            int realAvailableStock = availableStock - reservedStock;

            return realAvailableStock >= quantity;

        } catch (Exception e) {
            log.error("库存验证失败", e);
            return false;
        }
    }

    @Override
    public boolean validatePrice(Long productId, BigDecimal unitPrice) {
        try {
            WaterProduct product = productService.getProductById(productId);
            if (unitPrice.compareTo(product.getPurchasePrice()) < 0) {
                return false;
            }
            BigDecimal maxPrice = product.getSellingPrice().multiply(new BigDecimal("2"));
            return unitPrice.compareTo(maxPrice) <= 0;
        } catch (Exception e) {
            log.error("价格验证失败", e);
            return false;
        }
    }

    @Override
    public SaleRecord getSaleById(Long id) {
        return saleRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("销售记录不存在，ID: " + id));
    }

    @Override
    public SaleRecord getSaleByNo(String saleNo) {
        SaleRecord sale = saleRecordRepository.findBySaleNo(saleNo);
        if (sale == null) {
            throw new RuntimeException("销售记录不存在，单号: " + saleNo);
        }
        return sale;
    }

    @Override
    public List<SaleRecord> getAllSales() {
        return saleRecordRepository.findAll();
    }

    @Override
    public List<SaleRecord> getSalesByProductId(Long productId) {
        return saleRecordRepository.findByProductId(productId);
    }

    @Override
    public List<SaleRecord> getSalesByCustomerId(Long customerId) {
        return saleRecordRepository.findByCustomerId(customerId);
    }

    @Override
    public List<SaleRecord> getSalesByDateRange(LocalDate startDate, LocalDate endDate) {
        return saleRecordRepository.findBySaleDateBetween(startDate, endDate);
    }

    @Override
    public List<SaleRecord> getSalesByStatus(OrderStatus status) {
        return saleRecordRepository.findByOrderStatus(status);
    }

    @Override
    public List<SaleRecord> searchSales(String customerName, Long productId, OrderStatus status,
                                        LocalDate startDate, LocalDate endDate) {
        return saleRecordRepository.searchSales(customerName, productId, status, startDate, endDate);
    }

    @Override
    public BigDecimal getTodaySalesTotal() {
        LocalDate today = LocalDate.now();
        List<SaleRecord> todaySales = saleRecordRepository.findBySaleDateBetween(today, today);
        todaySales = todaySales.stream()
                .filter(s -> s.getOrderStatus() != OrderStatus.CANCELLED)
                .collect(Collectors.toList());
        return todaySales.stream()
                .map(SaleRecord::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public SaleStatisticsDTO getSaleStatistics(LocalDate startDate, LocalDate endDate) {
        try {
            List<SaleRecord> sales = saleRecordRepository.findBySaleDateBetween(startDate, endDate);
            sales = sales.stream()
                    .filter(s -> s.getOrderStatus() != OrderStatus.CANCELLED)
                    .collect(Collectors.toList());

            if (sales.isEmpty()) {
                SaleStatisticsDTO emptyStats = new SaleStatisticsDTO();
                emptyStats.setDate(LocalDate.now());
                emptyStats.setTotalSalesAmount(BigDecimal.ZERO);
                emptyStats.setTotalSalesQuantity(0);
                emptyStats.setTotalOrderCount(0);
                emptyStats.setAverageOrderAmount(BigDecimal.ZERO);
                emptyStats.setMaxOrderAmount(BigDecimal.ZERO);
                emptyStats.setMinOrderAmount(BigDecimal.ZERO);
                return emptyStats;
            }

            SaleStatisticsDTO stats = new SaleStatisticsDTO();
            stats.setDate(LocalDate.now());

            BigDecimal totalAmount = sales.stream()
                    .map(SaleRecord::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            stats.setTotalSalesAmount(totalAmount);

            int totalQuantity = sales.stream()
                    .mapToInt(SaleRecord::getSaleQuantity)
                    .sum();
            stats.setTotalSalesQuantity(totalQuantity);

            stats.setTotalOrderCount(sales.size());

            BigDecimal averageAmount = totalAmount.divide(
                    BigDecimal.valueOf(sales.size()), 2, RoundingMode.HALF_UP
            );
            stats.setAverageOrderAmount(averageAmount);

            BigDecimal maxAmount = sales.stream()
                    .map(SaleRecord::getTotalAmount)
                    .max(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            stats.setMaxOrderAmount(maxAmount);

            BigDecimal minAmount = sales.stream()
                    .map(SaleRecord::getTotalAmount)
                    .min(BigDecimal::compareTo)
                    .orElse(BigDecimal.ZERO);
            stats.setMinOrderAmount(minAmount);

            return stats;

        } catch (Exception e) {
            log.error("获取销售统计失败", e);
            throw new RuntimeException("获取销售统计失败: " + e.getMessage());
        }
    }

    @Override
    public List<ProductSalesRankDTO> getProductSalesRank(LocalDate startDate, LocalDate endDate, int limit) {
        try {
            List<Object[]> results = saleRecordRepository.getProductSalesRank(startDate, endDate, limit);
            List<ProductSalesRankDTO> ranks = new ArrayList<>();
            for (Object[] row : results) {
                ProductSalesRankDTO dto = new ProductSalesRankDTO();
                dto.setProductId(((Number) row[0]).longValue());
                dto.setProductName((String) row[1]);
                dto.setProductCode((String) row[2]);
                dto.setSaleQuantity(((Number) row[3]).intValue());
                dto.setSaleAmount((BigDecimal) row[4]);
                ranks.add(dto);
            }
            if (!ranks.isEmpty()) {
                BigDecimal totalAmount = ranks.stream()
                        .map(ProductSalesRankDTO::getSaleAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
                    for (ProductSalesRankDTO dto : ranks) {
                        BigDecimal percentage = dto.getSaleAmount()
                                .multiply(new BigDecimal("100"))
                                .divide(totalAmount, 2, RoundingMode.HALF_UP);
                        dto.setPercentage(percentage);
                    }
                }
            }
            return ranks;
        } catch (Exception e) {
            log.error("获取产品销售排行失败", e);
            throw new RuntimeException("获取产品销售排行失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getCustomerSalesRank(LocalDate startDate, LocalDate endDate, int limit) {
        try {
            List<Object[]> results = saleRecordRepository.getCustomerSalesRank(startDate, endDate, limit);
            List<Map<String, Object>> ranks = new ArrayList<>();
            for (Object[] row : results) {
                Map<String, Object> rank = new HashMap<>();
                rank.put("customerId", row[0] != null ? ((Number) row[0]).longValue() : null);
                rank.put("customerName", row[1]);
                rank.put("orderCount", ((Number) row[2]).intValue());
                rank.put("totalAmount", row[3]);
                ranks.add(rank);
            }
            return ranks;
        } catch (Exception e) {
            log.error("获取客户销售排行失败", e);
            throw new RuntimeException("获取客户销售排行失败: " + e.getMessage());
        }
    }

    @Override
    public List<Map<String, Object>> getDailySalesTrend(LocalDate startDate, LocalDate endDate) {
        try {
            List<Object[]> results = saleRecordRepository.getDailySalesStatistics(startDate, endDate);
            List<Map<String, Object>> trends = new ArrayList<>();
            for (Object[] row : results) {
                Map<String, Object> trend = new HashMap<>();
                trend.put("date", row[0]);
                trend.put("orderCount", ((Number) row[1]).longValue());
                trend.put("totalQuantity", ((Number) row[2]).longValue());
                trend.put("totalAmount", row[3]);
                trends.add(trend);
            }
            return trends;
        } catch (Exception e) {
            log.error("获取每日销售趋势失败", e);
            throw new RuntimeException("获取每日销售趋势失败: " + e.getMessage());
        }
    }
}