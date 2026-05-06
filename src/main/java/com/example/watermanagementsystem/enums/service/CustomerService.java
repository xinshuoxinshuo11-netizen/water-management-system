package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.entity.Customer;

import java.math.BigDecimal;
import java.util.List;

public interface CustomerService {

    Customer addCustomer(Customer customer);
    Customer updateCustomer(Long id, Customer customer);
    boolean deleteCustomer(Long id);
    Customer getCustomerById(Long id);
    Customer getCustomerByCode(String customerCode);
    Customer getCustomerByPhone(String phone);
    List<Customer> getAllCustomers();
    List<Customer> searchCustomers(String customerCode, String name, String phone);
    List<Customer> getTopCustomersByAmount(int limit);
    List<Customer> getRegularCustomers(int minTimes);
    void updateCustomerPurchaseStats(Long customerId, BigDecimal purchaseAmount);
    void adjustCustomerPoints(Long customerId, Integer points, String reason);
    void recalculateCustomerStats(Long customerId);
}