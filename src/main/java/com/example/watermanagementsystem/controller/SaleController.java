package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.dto.ProductSalesRankDTO;
import com.example.watermanagementsystem.dto.SaleStatisticsDTO;
import com.example.watermanagementsystem.entity.Customer;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.entity.WaterProduct;
import com.example.watermanagementsystem.enums.OrderStatus;
import com.example.watermanagementsystem.enums.service.CustomerService;
import com.example.watermanagementsystem.enums.service.SaleService;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/sales")
public class SaleController {

    @Autowired
    private SaleService saleService;

    @Autowired
    private WaterProductService productService;

    @Autowired
    private CustomerService customerService;

    // 销售记录列表 - 修复版本
    @GetMapping("/list")
    public String listSales(Model model,
                            @RequestParam(required = false) String success,
                            @RequestParam(required = false) String error,
                            @RequestParam(required = false) String customerName,
                            @RequestParam(required = false) Long productId,
                            @RequestParam(required = false) String status,
                            @RequestParam(required = false) String startDateStr,  // 改为 String
                            @RequestParam(required = false) String endDateStr) {  // 改为 String

        try {
            List<SaleRecord> sales;

            // 转换日期参数
            LocalDate startDate = null;
            LocalDate endDate = null;

            if (startDateStr != null && !startDateStr.trim().isEmpty()) {
                try {
                    startDate = LocalDate.parse(startDateStr);
                } catch (Exception e) {
                    // 忽略解析错误
                }
            }

            if (endDateStr != null && !endDateStr.trim().isEmpty()) {
                try {
                    endDate = LocalDate.parse(endDateStr);
                } catch (Exception e) {
                    // 忽略解析错误
                }
            }

            // 转换状态参数 - 修复语法
            OrderStatus orderStatus = null;
            if (status != null && !status.trim().isEmpty()) {
                try {
                    orderStatus = OrderStatus.valueOf(status.toUpperCase()); // 直接使用 valueOf
                } catch (Exception e) {
                    // 如果直接转换失败，尝试使用自定义方法
                    try {
                        // 如果 OrderStatus 类中有 fromValue 方法，使用它
                        orderStatus = OrderStatus.valueOf(status);
                    } catch (Exception ex) {
                        // 最后尝试匹配中文描述
                        for (OrderStatus os : OrderStatus.values()) {
                            if (os.getDescription().equals(status)) {
                                orderStatus = os;
                                break;
                            }
                        }
                    }
                }
            }

            sales = saleService.searchSales(customerName, productId, orderStatus, startDate, endDate);

            model.addAttribute("sales", sales);
            model.addAttribute("success", success);
            model.addAttribute("error", error);
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("orderStatuses", OrderStatus.values());

            // 保留查询条件
            model.addAttribute("customerName", customerName);
            model.addAttribute("productId", productId);
            model.addAttribute("status", status);
            model.addAttribute("startDate", startDateStr);  // 保持原始字符串
            model.addAttribute("endDate", endDateStr);      // 保持原始字符串

        } catch (Exception e) {
            model.addAttribute("error", "查询销售记录失败：" + e.getMessage());
            model.addAttribute("sales", new ArrayList<>());
            model.addAttribute("products", new ArrayList<>());
        }
        return "sale/list";
    }

    // 销售统计页面 - 修复版本
    @GetMapping("/statistics")
    public String showStatistics(Model model,
                                 @RequestParam(required = false) String startDateStr,
                                 @RequestParam(required = false) String endDateStr) {

        try {
            LocalDate startDate;
            LocalDate endDate;

            // 处理开始日期
            if (startDateStr != null && !startDateStr.trim().isEmpty()) {
                try {
                    startDate = LocalDate.parse(startDateStr);
                } catch (Exception e) {
                    // 默认查询最近30天
                    startDate = LocalDate.now().minusDays(30);
                }
            } else {
                // 默认查询最近30天
                startDate = LocalDate.now().minusDays(30);
            }

            // 处理结束日期
            if (endDateStr != null && !endDateStr.trim().isEmpty()) {
                try {
                    endDate = LocalDate.parse(endDateStr);
                } catch (Exception e) {
                    endDate = LocalDate.now();
                }
            } else {
                endDate = LocalDate.now();
            }

            // 确保开始日期不晚于结束日期
            if (startDate.isAfter(endDate)) {
                startDate = endDate.minusDays(30);
            }

            // 获取销售统计
            SaleStatisticsDTO statistics = saleService.getSaleStatistics(startDate, endDate);
            model.addAttribute("statistics", statistics);

            // 获取产品销售排行
            List<ProductSalesRankDTO> productRank = saleService.getProductSalesRank(startDate, endDate, 10);
            model.addAttribute("productRank", productRank);

            // 获取客户销售排行
            List<Map<String, Object>> customerRank = saleService.getCustomerSalesRank(startDate, endDate, 10);
            model.addAttribute("customerRank", customerRank);

            // 获取每日销售趋势
            List<Map<String, Object>> dailyTrend = saleService.getDailySalesTrend(startDate, endDate);
            model.addAttribute("dailyTrend", dailyTrend);

            model.addAttribute("startDate", startDate.toString());
            model.addAttribute("endDate", endDate.toString());

        } catch (Exception e) {
            model.addAttribute("error", "获取统计信息失败：" + e.getMessage());
        }

        return "sale/statistics";
    }

    // 其他方法保持不变...

    // 显示添加页面
    @GetMapping("/add")
    public String showAddForm(Model model) {
        try {
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("customers", customerService.getAllCustomers());
            model.addAttribute("saleRecord", new SaleRecord());
            model.addAttribute("today", LocalDate.now());
        } catch (Exception e) {
            model.addAttribute("products", new ArrayList<>());
            model.addAttribute("customers", new ArrayList<>());
        }
        return "sale/add";
    }

    // 提交销售记录
    @PostMapping("/add")
    public String addSale(@RequestParam Long productId,
                          @RequestParam(required = false) Long customerId,
                          @RequestParam String customerName,
                          @RequestParam Integer saleQuantity,
                          @RequestParam BigDecimal unitPrice,
                          @RequestParam(required = false) String saleDate,
                          @RequestParam(required = false) String deliveryAddress,
                          @RequestParam(required = false) String deliveryPerson,
                          @RequestParam(required = false) String deliveryPhone,
                          @RequestParam(required = false) String operator,
                          @RequestParam(required = false) String remark) {

        try {
            // 1. 基础校验
            if (saleQuantity == null || saleQuantity <= 0) {
                return "redirect:/sales/list?error=" +
                        UriUtils.encode("销售数量必须大于0！", StandardCharsets.UTF_8);
            }

            if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                return "redirect:/sales/list?error=" +
                        UriUtils.encode("销售单价必须大于0！", StandardCharsets.UTF_8);
            }

            // 2. 创建销售记录
            SaleRecord saleRecord = new SaleRecord();

            // 设置产品
            saleRecord.setProduct(productService.getProductById(productId));

            // 设置客户
            if (customerId != null) {
                Customer customer = customerService.getCustomerById(customerId);
                saleRecord.setCustomer(customer);
            } else {
                saleRecord.setCustomerNameBackup(customerName);
            }

            saleRecord.setSaleQuantity(saleQuantity);
            saleRecord.setUnitPrice(unitPrice);

            if (saleDate != null && !saleDate.isEmpty()) {
                saleRecord.setSaleDate(LocalDate.parse(saleDate));
            } else {
                saleRecord.setSaleDate(LocalDate.now());
            }

            saleRecord.setDeliveryAddress(deliveryAddress);
            saleRecord.setDeliveryPerson(deliveryPerson);
            saleRecord.setDeliveryPhone(deliveryPhone);
            saleRecord.setOperator(operator);
            saleRecord.setRemark(remark);

            // 3. 保存销售记录
            saleService.addSale(saleRecord);

            return "redirect:/sales/list?success=" +
                    UriUtils.encode("销售记录新增成功！", StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("新增失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 显示编辑页面
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            SaleRecord saleRecord = saleService.getSaleById(id);
            model.addAttribute("saleRecord", saleRecord);
            model.addAttribute("products", productService.getAllProducts());
            model.addAttribute("customers", customerService.getAllCustomers());
            return "sale/edit";
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("编辑失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 更新销售记录
    @PostMapping("/update")
    public String updateSale(@RequestParam Long id,
                             @RequestParam Long productId,
                             @RequestParam(required = false) Long customerId,
                             @RequestParam String customerName,
                             @RequestParam Integer saleQuantity,
                             @RequestParam BigDecimal unitPrice,
                             @RequestParam String saleDate,
                             @RequestParam(required = false) String deliveryAddress,
                             @RequestParam(required = false) String deliveryPerson,
                             @RequestParam(required = false) String deliveryPhone,
                             @RequestParam(required = false) String operator,
                             @RequestParam(required = false) String remark) {

        try {
            // 1. 创建销售记录对象
            SaleRecord saleRecord = new SaleRecord();
            saleRecord.setId(id);
            saleRecord.setProduct(productService.getProductById(productId));

            // 设置客户
            if (customerId != null) {
                Customer customer = customerService.getCustomerById(customerId);
                saleRecord.setCustomer(customer);
            } else {
                saleRecord.setCustomerNameBackup(customerName);
            }

            saleRecord.setSaleQuantity(saleQuantity);
            saleRecord.setUnitPrice(unitPrice);
            saleRecord.setSaleDate(LocalDate.parse(saleDate));
            saleRecord.setDeliveryAddress(deliveryAddress);
            saleRecord.setDeliveryPerson(deliveryPerson);
            saleRecord.setDeliveryPhone(deliveryPhone);
            saleRecord.setOperator(operator);
            saleRecord.setRemark(remark);

            // 2. 更新销售记录
            saleService.updateSale(id, saleRecord);

            return "redirect:/sales/list?success=" +
                    UriUtils.encode("销售记录更新成功！", StandardCharsets.UTF_8);

        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("更新失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 查看销售详情
    @GetMapping("/view/{id}")
    public String viewSale(@PathVariable Long id, Model model) {
        try {
            SaleRecord saleRecord = saleService.getSaleById(id);
            model.addAttribute("saleRecord", saleRecord);
            return "sale/view";
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("查看失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 删除销售记录
    @GetMapping("/delete/{id}")
    public String deleteSale(@PathVariable Long id) {
        try {
            saleService.deleteSale(id);
            return "redirect:/sales/list?success=" +
                    UriUtils.encode("销售记录删除成功！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("删除失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 订单状态管理
    @PostMapping("/status/process/{id}")
    public String processOrder(@PathVariable Long id,
                               @RequestParam(required = false) String operator) {
        try {
            saleService.processOrder(id, operator);
            return "redirect:/sales/list?success=" +
                    UriUtils.encode("订单已开始处理！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("处理失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/status/ship/{id}")
    public String shipOrder(@PathVariable Long id,
                            @RequestParam String deliveryDate,
                            @RequestParam String deliveryPerson,
                            @RequestParam String deliveryPhone,
                            @RequestParam String deliveryAddress,
                            @RequestParam(required = false) String operator) {
        try {
            saleService.shipOrder(id, LocalDate.parse(deliveryDate),
                    deliveryPerson, deliveryPhone, deliveryAddress, operator);
            return "redirect:/sales/list?success=" +
                    UriUtils.encode("订单已发货！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("发货失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/status/complete/{id}")
    public String completeOrder(@PathVariable Long id,
                                @RequestParam(required = false) String operator) {
        try {
            saleService.completeOrder(id, operator);
            return "redirect:/sales/list?success=" +
                    UriUtils.encode("订单已完成！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("完成失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    @PostMapping("/status/cancel/{id}")
    public String cancelOrder(@PathVariable Long id,
                              @RequestParam String reason,
                              @RequestParam(required = false) String operator) {
        try {
            saleService.cancelOrder(id, reason, operator);
            return "redirect:/sales/list?success=" +
                    UriUtils.encode("订单已取消！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/sales/list?error=" +
                    UriUtils.encode("取消失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // API接口：获取所有产品（供AJAX调用）
    @GetMapping("/api/products")
    @ResponseBody
    public List<WaterProduct> getAllProducts() {
        return productService.getAllProducts();
    }

    // API接口：获取所有客户（供AJAX调用）
    @GetMapping("/api/customers")
    @ResponseBody
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    // API接口：库存验证
    @GetMapping("/api/validate-stock")
    @ResponseBody
    public Map<String, Object> validateStock(@RequestParam Long productId,
                                             @RequestParam Integer quantity,
                                             @RequestParam(required = false) Long excludeSaleId) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean isValid = saleService.validateStock(productId, quantity, excludeSaleId);
            result.put("success", true);
            result.put("valid", isValid);
            result.put("message", isValid ? "库存充足" : "库存不足");
        } catch (Exception e) {
            result.put("success", false);
            result.put("valid", false);
            result.put("message", e.getMessage());
        }
        return result;
    }

    // API接口：价格验证
    @GetMapping("/api/validate-price")
    @ResponseBody
    public Map<String, Object> validatePrice(@RequestParam Long productId,
                                             @RequestParam BigDecimal unitPrice) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean isValid = saleService.validatePrice(productId, unitPrice);
            result.put("success", true);
            result.put("valid", isValid);
            result.put("message", isValid ? "价格合理" : "价格异常");
        } catch (Exception e) {
            result.put("success", false);
            result.put("valid", false);
            result.put("message", e.getMessage());
        }
        return result;
    }
}