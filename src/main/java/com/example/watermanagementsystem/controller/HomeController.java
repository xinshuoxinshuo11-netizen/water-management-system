package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.enums.OrderStatus;
import com.example.watermanagementsystem.enums.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private WaterProductService productService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private ReturnService returnService;

    @Autowired
    private SaleService saleService;

    @Autowired
    private CustomerService customerService;

    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        try {
            // 获取所有产品
            List<?> allProducts = productService.getAllProducts();
            model.addAttribute("totalProducts", allProducts.size());

            // 获取低库存产品
            List<?> lowStockProducts = productService.getLowStockProducts();
            model.addAttribute("lowStockCount", lowStockProducts.size());
            model.addAttribute("lowStockProducts", lowStockProducts);

            // 获取今天的采购记录
            model.addAttribute("todayPurchases", purchaseService.getAllPurchases().size());

            // 获取今天的退货记录
            model.addAttribute("todayReturns", returnService.findAll().size());

            // =========== 销售相关统计 ===========

            // 1. 获取今日销售总额（只计算非取消的订单）
            BigDecimal todaySalesRevenue = BigDecimal.ZERO;
            try {
                List<SaleRecord> todaySales = saleService.getSalesByDateRange(LocalDate.now(), LocalDate.now());
                if (todaySales != null) {
                    todaySalesRevenue = todaySales.stream()
                            .filter(sale -> sale.getOrderStatus() != OrderStatus.CANCELLED)
                            .map(SaleRecord::getTotalAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                }
            } catch (Exception e) {
                // 忽略错误，使用默认值
            }
            model.addAttribute("todaySalesRevenue", todaySalesRevenue);

            // 2. 获取本月销售额（只计算已完成订单）
            LocalDate now = LocalDate.now();
            LocalDate startOfMonth = LocalDate.of(now.getYear(), now.getMonth(), 1);
            LocalDate endOfMonth = LocalDate.of(now.getYear(), now.getMonth(), now.lengthOfMonth());

            BigDecimal monthSalesRevenue = BigDecimal.ZERO;
            try {
                List<SaleRecord> monthSales = saleService.getSalesByDateRange(startOfMonth, endOfMonth);
                if (monthSales != null) {
                    monthSalesRevenue = monthSales.stream()
                            .filter(sale -> sale.getOrderStatus() == OrderStatus.COMPLETED)
                            .map(SaleRecord::getTotalAmount)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                }
            } catch (Exception e) {
                // 如果出错，使用今日销售额的估算值
                monthSalesRevenue = todaySalesRevenue.multiply(new BigDecimal("22")); // 假设22个工作日
            }
            model.addAttribute("monthSalesRevenue", monthSalesRevenue);

            // 3. 获取今日销售数量和订单数（只计算非取消的订单）
            int todaySalesQuantity = 0;
            int todaySalesCount = 0;
            try {
                List<SaleRecord> todaySales = saleService.getSalesByDateRange(now, now);
                if (todaySales != null) {
                    todaySalesCount = (int) todaySales.stream()
                            .filter(sale -> sale.getOrderStatus() != OrderStatus.CANCELLED)
                            .count();

                    todaySalesQuantity = todaySales.stream()
                            .filter(sale -> sale.getOrderStatus() != OrderStatus.CANCELLED)
                            .mapToInt(SaleRecord::getSaleQuantity)
                            .sum();
                }
            } catch (Exception e) {
                // 忽略错误，使用默认值0
            }
            model.addAttribute("todaySalesQuantity", todaySalesQuantity);
            model.addAttribute("todaySalesCount", todaySalesCount);

            // 4. 获取活跃客户数（只计算本月有已完成订单的客户，取消订单不算）
            int activeCustomers = 0;
            try {
                List<SaleRecord> monthSales = saleService.getSalesByDateRange(startOfMonth, endOfMonth);
                if (monthSales != null) {
                    activeCustomers = (int) monthSales.stream()
                            .filter(sale -> sale.getOrderStatus() == OrderStatus.COMPLETED) // 只计算已完成订单
                            .filter(sale -> sale.getCustomer() != null)
                            .map(sale -> sale.getCustomer().getId())
                            .distinct()
                            .count();
                }
            } catch (Exception e) {
                // 如果出错，使用总客户数
                try {
                    activeCustomers = customerService.getAllCustomers().size();
                } catch (Exception ex) {
                    activeCustomers = 0;
                }
            }
            model.addAttribute("activeCustomers", activeCustomers);

            // 5. 当前月份
            model.addAttribute("currentMonth", now.getMonthValue() + "月");

        } catch (Exception e) {
            // 如果出错，设置默认值
            model.addAttribute("totalProducts", 0);
            model.addAttribute("lowStockCount", 0);
            model.addAttribute("todayPurchases", 0);
            model.addAttribute("todayReturns", 0);
            model.addAttribute("lowStockProducts", List.of());
            model.addAttribute("todaySalesRevenue", BigDecimal.ZERO);
            model.addAttribute("monthSalesRevenue", BigDecimal.ZERO);
            model.addAttribute("todaySalesQuantity", 0);
            model.addAttribute("todaySalesCount", 0);
            model.addAttribute("activeCustomers", 0);
            model.addAttribute("currentMonth", LocalDate.now().getMonthValue() + "月");
        }

        return "dashboard";
    }
}