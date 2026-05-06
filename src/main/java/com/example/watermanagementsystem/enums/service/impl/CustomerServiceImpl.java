package com.example.watermanagementsystem.enums.service.impl;

import com.example.watermanagementsystem.entity.Customer;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.enums.OrderStatus;
import com.example.watermanagementsystem.repository.CustomerRepository;
import com.example.watermanagementsystem.repository.SaleRecordRepository;
import com.example.watermanagementsystem.enums.service.CustomerService;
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
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private SaleRecordRepository saleRecordRepository;

    // =============== 核心修复方法 ===============

    @Override
    @Transactional
    public void updateCustomerPurchaseStats(Long customerId, BigDecimal purchaseAmount) {
        try {
            Customer customer = getCustomerById(customerId);

            log.info("开始更新客户统计，客户ID: {}，金额: {}", customerId, purchaseAmount);

            if (purchaseAmount.compareTo(BigDecimal.ZERO) > 0) {
                // 增加购买记录
                customer.setTotalPurchaseAmount(
                        customer.getTotalPurchaseAmount().add(purchaseAmount)
                );
                customer.setTotalPurchaseTimes(customer.getTotalPurchaseTimes() + 1);

                // 计算积分（1元 = 1积分）
                int pointsToAdd = purchaseAmount.intValue();
                if (pointsToAdd > 0) {
                    customer.setPoints(customer.getPoints() + pointsToAdd);
                }

                log.info("增加购买记录 - 客户: {}，增加金额: {}，增加后总金额: {}，消费次数: {}，积分: {}",
                        customer.getName(), purchaseAmount,
                        customer.getTotalPurchaseAmount(), customer.getTotalPurchaseTimes(), customer.getPoints());
            } else if (purchaseAmount.compareTo(BigDecimal.ZERO) < 0) {
                // 减少购买记录
                BigDecimal removeAmount = purchaseAmount.negate();
                customer.setTotalPurchaseAmount(
                        customer.getTotalPurchaseAmount().subtract(removeAmount)
                );
                if (customer.getTotalPurchaseTimes() > 0) {
                    customer.setTotalPurchaseTimes(customer.getTotalPurchaseTimes() - 1);
                }

                // 扣除积分
                int pointsToRemove = removeAmount.intValue();
                if (pointsToRemove > 0 && customer.getPoints() >= pointsToRemove) {
                    customer.setPoints(customer.getPoints() - pointsToRemove);
                }

                log.info("减少购买记录 - 客户: {}，减少金额: {}，减少后总金额: {}，消费次数: {}，积分: {}",
                        customer.getName(), removeAmount,
                        customer.getTotalPurchaseAmount(), customer.getTotalPurchaseTimes(), customer.getPoints());
            }

            customer.setUpdateTime(LocalDateTime.now());
            customerRepository.save(customer);

            log.info("更新客户购买统计成功，ID: {}，姓名: {}，累计金额: {}，消费次数: {}，积分: {}",
                    customerId, customer.getName(), customer.getTotalPurchaseAmount(),
                    customer.getTotalPurchaseTimes(), customer.getPoints());

        } catch (Exception e) {
            log.error("更新客户购买统计失败", e);
            throw new RuntimeException("更新客户购买统计失败: " + e.getMessage());
        }
    }

    // 重新计算客户所有统计（修复数据用）
    @Override
    @Transactional
    public void recalculateCustomerStats(Long customerId) {
        try {
            Customer customer = getCustomerById(customerId);

            log.info("开始重新计算客户统计，客户ID: {}，姓名: {}", customerId, customer.getName());

            // 获取该客户的所有销售记录
            List<SaleRecord> customerSales = saleRecordRepository.findByCustomerId(customerId);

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

            log.info("重新计算客户统计成功，ID: {}，姓名: {}，总金额: {}，消费次数: {}，积分: {}，平均消费: {}",
                    customerId, customer.getName(), totalAmount, purchaseTimes, points, customer.getAverageAmount());

        } catch (Exception e) {
            log.error("重新计算客户统计失败", e);
            throw new RuntimeException("重新计算客户统计失败: " + e.getMessage());
        }
    }

    // 修复所有客户统计
    @Transactional
    public String fixAllCustomerStats() {
        try {
            List<Customer> allCustomers = customerRepository.findAll();
            int fixedCount = 0;

            for (Customer customer : allCustomers) {
                recalculateCustomerStats(customer.getId());
                fixedCount++;
            }

            return String.format("成功修复 %d 个客户的统计信息", fixedCount);

        } catch (Exception e) {
            log.error("修复所有客户统计失败", e);
            return "修复失败: " + e.getMessage();
        }
    }

    // =============== 排行榜方法 ===============


    @Override
    public List<Customer> getTopCustomersByAmount(int limit) {
        try {
            return customerRepository.findTopCustomersByAmount(limit);
        } catch (Exception e) {
            log.error("获取客户排行失败", e);
            throw new RuntimeException("获取客户排行失败: " + e.getMessage());
        }
    }
    // 计算排行榜统计数据
    public BigDecimal getRankTotalAmount(List<Customer> customers) {
        return customers.stream()
                .map(Customer::getTotalPurchaseAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRankAverageAmount(List<Customer> customers) {
        if (customers.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = getRankTotalAmount(customers);
        return total.divide(BigDecimal.valueOf(customers.size()), 2, BigDecimal.ROUND_HALF_UP);
    }

    // =============== 其他基础方法 ===============

    @Override
    @Transactional
    public Customer addCustomer(Customer customer) {
        try {
            // 检查客户编号是否重复
            if (customerRepository.findByCustomerCode(customer.getCustomerCode()) != null) {
                throw new RuntimeException("客户编号已存在: " + customer.getCustomerCode());
            }

            // 检查手机号是否重复
            if (customer.getPhone() != null &&
                    customerRepository.findByPhone(customer.getPhone()) != null) {
                throw new RuntimeException("手机号已存在: " + customer.getPhone());
            }

            // 设置创建时间
            customer.setCreateTime(LocalDateTime.now());
            customer.setUpdateTime(LocalDateTime.now());

            Customer savedCustomer = customerRepository.save(customer);
            log.info("新增客户成功，编号: {}，姓名: {}",
                    savedCustomer.getCustomerCode(), savedCustomer.getName());

            return savedCustomer;

        } catch (Exception e) {
            log.error("新增客户失败", e);
            throw new RuntimeException("新增客户失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public Customer updateCustomer(Long id, Customer customer) {
        try {
            Customer existingCustomer = getCustomerById(id);

            // 检查客户编号是否重复（排除自身）
            if (customer.getCustomerCode() != null &&
                    !customer.getCustomerCode().equals(existingCustomer.getCustomerCode())) {
                Customer duplicate = customerRepository.findByCustomerCode(customer.getCustomerCode());
                if (duplicate != null && !duplicate.getId().equals(id)) {
                    throw new RuntimeException("客户编号已存在: " + customer.getCustomerCode());
                }
            }

            // 检查手机号是否重复（排除自身）
            if (customer.getPhone() != null &&
                    !customer.getPhone().equals(existingCustomer.getPhone())) {
                Customer duplicate = customerRepository.findByPhone(customer.getPhone());
                if (duplicate != null && !duplicate.getId().equals(id)) {
                    throw new RuntimeException("手机号已存在: " + customer.getPhone());
                }
            }

            // 更新字段
            existingCustomer.setCustomerCode(customer.getCustomerCode());
            existingCustomer.setName(customer.getName());
            existingCustomer.setPhone(customer.getPhone());
            existingCustomer.setAddress(customer.getAddress());
            existingCustomer.setContactPerson(customer.getContactPerson());
            existingCustomer.setEmail(customer.getEmail());
            existingCustomer.setCustomerType(customer.getCustomerType());
            existingCustomer.setRemark(customer.getRemark());
            existingCustomer.setUpdateTime(LocalDateTime.now());

            Customer updatedCustomer = customerRepository.save(existingCustomer);
            log.info("更新客户成功，ID: {}，姓名: {}", id, updatedCustomer.getName());

            return updatedCustomer;

        } catch (Exception e) {
            log.error("更新客户失败", e);
            throw new RuntimeException("更新客户失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean deleteCustomer(Long id) {
        try {
            Customer customer = getCustomerById(id);
            customerRepository.deleteById(id);
            log.info("删除客户成功，ID: {}，姓名: {}", id, customer.getName());
            return true;
        } catch (Exception e) {
            log.error("删除客户失败", e);
            throw new RuntimeException("删除客户失败: " + e.getMessage());
        }
    }

    @Override
    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("客户不存在，ID: " + id));
    }

    @Override
    public Customer getCustomerByCode(String customerCode) {
        Customer customer = customerRepository.findByCustomerCode(customerCode);
        if (customer == null) {
            throw new RuntimeException("客户不存在，编号: " + customerCode);
        }
        return customer;
    }

    @Override
    public Customer getCustomerByPhone(String phone) {
        Customer customer = customerRepository.findByPhone(phone);
        if (customer == null) {
            throw new RuntimeException("客户不存在，手机号: " + phone);
        }
        return customer;
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public List<Customer> searchCustomers(String customerCode, String name, String phone) {
        return customerRepository.searchCustomers(customerCode, name, phone);
    }

    @Override
    public List<Customer> getRegularCustomers(int minTimes) {
        return customerRepository.findRegularCustomers(minTimes);
    }

    @Override
    @Transactional
    public void adjustCustomerPoints(Long customerId, Integer points, String reason) {
        try {
            Customer customer = getCustomerById(customerId);

            if (points > 0) {
                customer.setPoints(customer.getPoints() + points);
            } else if (points < 0) {
                int absPoints = Math.abs(points);
                if (customer.getPoints() >= absPoints) {
                    customer.setPoints(customer.getPoints() - absPoints);
                } else {
                    customer.setPoints(0);
                }
            }

            customer.setRemark((customer.getRemark() != null ? customer.getRemark() + "\n" : "") +
                    "积分调整: " + points + " (" + reason + ") - " + LocalDateTime.now());
            customerRepository.save(customer);

            log.info("调整客户积分成功，ID: {}，调整积分: {}，原因: {}，新积分: {}",
                    customerId, points, reason, customer.getPoints());

        } catch (Exception e) {
            log.error("调整客户积分失败", e);
            throw new RuntimeException("调整客户积分失败: " + e.getMessage());
        }
    }
}