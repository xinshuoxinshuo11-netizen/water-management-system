package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.Customer;
import com.example.watermanagementsystem.enums.service.CustomerService;
import com.example.watermanagementsystem.enums.service.impl.CustomerServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequestMapping("/customers")
public class CustomerController {
    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);

    @Autowired
    private CustomerService customerService;

    // 客户列表页面
    @GetMapping("/list")
    public String listCustomers(Model model,
                                @RequestParam(required = false) String success,
                                @RequestParam(required = false) String error,
                                @RequestParam(required = false) String customerCode,
                                @RequestParam(required = false) String name,
                                @RequestParam(required = false) String phone) {

        try {
            List<Customer> customers;

            if (customerCode != null || name != null || phone != null) {
                // 搜索模式
                customers = customerService.searchCustomers(customerCode, name, phone);
            } else {
                // 普通模式：获取所有客户
                customers = customerService.getAllCustomers();
            }

            model.addAttribute("customers", customers);
            model.addAttribute("success", success);
            model.addAttribute("error", error);
            model.addAttribute("customerCode", customerCode);
            model.addAttribute("name", name);
            model.addAttribute("phone", phone);

        } catch (Exception e) {
            log.error("查询客户失败", e);
            model.addAttribute("error", "查询客户失败：" + e.getMessage());
            model.addAttribute("customers", new ArrayList<>());
        }
        return "customer/list";
    }
    // 客户消费排行榜
    @GetMapping("/top")
    public String showTopCustomers(Model model,
                                   @RequestParam(defaultValue = "10") int limit) {
        try {
            List<Customer> topCustomers = customerService.getTopCustomersByAmount(limit);

            // 计算排行榜统计数据
            BigDecimal totalAmount = BigDecimal.ZERO;
            int totalCustomers = topCustomers.size();

            for (Customer customer : topCustomers) {
                totalAmount = totalAmount.add(customer.getTotalPurchaseAmount());
            }

            BigDecimal averageAmount = BigDecimal.ZERO;
            if (totalCustomers > 0) {
                averageAmount = totalAmount.divide(new BigDecimal(totalCustomers), 2, BigDecimal.ROUND_HALF_UP);
            }

            model.addAttribute("customers", topCustomers);
            model.addAttribute("limit", limit);
            model.addAttribute("totalAmount", totalAmount);
            model.addAttribute("averageAmount", averageAmount);
            model.addAttribute("totalCustomers", totalCustomers);

        } catch (Exception e) {
            model.addAttribute("error", "获取客户排行失败：" + e.getMessage());
            model.addAttribute("customers", new ArrayList<>());
        }
        return "customer/top";
    }

    // 修复单个客户的统计
    @GetMapping("/fix/{id}")
    public String fixCustomerStats(@PathVariable Long id) {
        try {
            customerService.recalculateCustomerStats(id);

            return "redirect:/customers/list?success=" +
                    UriUtils.encode("客户统计已修复！", StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("修复失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 修复所有客户的统计
    @GetMapping("/fix-all")
    public String fixAllCustomerStats() {
        try {
            if (customerService instanceof CustomerServiceImpl) {
                String result = ((CustomerServiceImpl) customerService).fixAllCustomerStats();
                return "redirect:/customers/list?success=" +
                        UriUtils.encode(result, StandardCharsets.UTF_8);
            } else {
                return "redirect:/customers/list?error=" +
                        UriUtils.encode("无法执行修复操作", StandardCharsets.UTF_8);
            }

        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("修复失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 显示添加页面
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer/add";
    }

    // 添加客户
    @PostMapping("/add")
    public String addCustomer(@RequestParam String customerCode,
                              @RequestParam String name,
                              @RequestParam(required = false) String phone,
                              @RequestParam(required = false) String address,
                              @RequestParam(required = false) String contactPerson,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) String customerType,
                              @RequestParam(required = false) String remark) {
        try {
            Customer customer = new Customer();
            customer.setCustomerCode(customerCode);
            customer.setName(name);
            customer.setPhone(phone);
            customer.setAddress(address);
            customer.setContactPerson(contactPerson);
            customer.setEmail(email);
            customer.setCustomerType(customerType);
            customer.setRemark(remark);
            customer.setCreateTime(LocalDateTime.now());
            customer.setUpdateTime(LocalDateTime.now());

            customerService.addCustomer(customer);

            return "redirect:/customers/list?success=" +
                    UriUtils.encode("客户添加成功！", StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("添加失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 显示编辑页面
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            Customer customer = customerService.getCustomerById(id);
            model.addAttribute("customer", customer);
            return "customer/edit";
        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("编辑失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 更新客户
    @PostMapping("/update")
    public String updateCustomer(@RequestParam Long id,
                                 @RequestParam String customerCode,
                                 @RequestParam String name,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String address,
                                 @RequestParam(required = false) String contactPerson,
                                 @RequestParam(required = false) String email,
                                 @RequestParam(required = false) String customerType,
                                 @RequestParam(required = false) String remark) {
        try {
            Customer customer = new Customer();
            customer.setId(id);
            customer.setCustomerCode(customerCode);
            customer.setName(name);
            customer.setPhone(phone);
            customer.setAddress(address);
            customer.setContactPerson(contactPerson);
            customer.setEmail(email);
            customer.setCustomerType(customerType);
            customer.setRemark(remark);
            customer.setUpdateTime(LocalDateTime.now());

            customerService.updateCustomer(id, customer);

            return "redirect:/customers/list?success=" +
                    UriUtils.encode("客户更新成功！", StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("更新失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 查看客户详情
    @GetMapping("/view/{id}")
    public String viewCustomer(@PathVariable Long id, Model model) {
        try {
            Customer customer = customerService.getCustomerById(id);
            model.addAttribute("customer", customer);
            return "customer/view";
        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("查看失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 删除客户
    @GetMapping("/delete/{id}")
    public String deleteCustomer(@PathVariable Long id) {
        try {
            customerService.deleteCustomer(id);
            return "redirect:/customers/list?success=" +
                    UriUtils.encode("客户删除成功！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("删除失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }
    // 重新计算所有客户统计
    @GetMapping("/recalculate-all")
    public String recalculateAllCustomerStats() {
        try {
            List<Customer> allCustomers = customerService.getAllCustomers();
            int count = 0;

            for (Customer customer : allCustomers) {
                try {
                    customerService.recalculateCustomerStats(customer.getId());
                    count++;
                } catch (Exception e) {
                    log.error("重新计算客户ID={}统计失败", customer.getId(), e);
                }
            }

            return "redirect:/customers/list?success=" +
                    UriUtils.encode("已重新计算 " + count + " 个客户的统计信息", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/customers/list?error=" +
                    UriUtils.encode("重新计算失败: " + e.getMessage(), StandardCharsets.UTF_8);
        }
    }
}