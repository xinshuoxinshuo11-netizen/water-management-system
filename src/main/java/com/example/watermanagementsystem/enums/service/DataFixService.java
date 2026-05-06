package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.entity.Customer;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.enums.OrderStatus;
import com.example.watermanagementsystem.repository.CustomerRepository;
import com.example.watermanagementsystem.repository.SaleRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DataFixService {

    private static final Logger log = LoggerFactory.getLogger(DataFixService.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SaleRecordRepository saleRecordRepository;

    @Autowired
    private CustomerService customerService;

    @Transactional
    public String fixAllCustomerStats() {
        try {
            List<Customer> allCustomers = customerRepository.findAll();
            int fixedCount = 0;

            for (Customer customer : allCustomers) {
                // 获取该客户的所有销售记录
                List<SaleRecord> customerSales = saleRecordRepository.findByCustomerId(customer.getId());

                // 只计算已完成的订单
                List<SaleRecord> completedSales = customerSales.stream()
                        .filter(s -> s.getOrderStatus() == OrderStatus.COMPLETED)
                        .collect(Collectors.toList());

                // 计算总金额
                BigDecimal totalAmount = completedSales.stream()
                        .map(SaleRecord::getTotalAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 计算消费次数
                int purchaseTimes = completedSales.size();

                // 计算积分（1元 = 1积分）
                int points = totalAmount.intValue();

                // 更新客户
                customer.setTotalPurchaseAmount(totalAmount);
                customer.setTotalPurchaseTimes(purchaseTimes);
                customer.setPoints(points);
                customer.setUpdateTime(LocalDateTime.now());

                customerRepository.save(customer);
                fixedCount++;

                log.info("修复客户统计 - ID: {}, 姓名: {}, 总金额: {}, 消费次数: {}, 积分: {}",
                        customer.getId(), customer.getName(), totalAmount, purchaseTimes, points);
            }

            return String.format("成功修复 %d 个客户的统计信息", fixedCount);

        } catch (Exception e) {
            log.error("修复客户统计失败", e);
            return "修复失败: " + e.getMessage();
        }
    }
}