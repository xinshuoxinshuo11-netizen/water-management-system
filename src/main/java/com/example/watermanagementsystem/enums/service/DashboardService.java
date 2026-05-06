package com.example.watermanagementsystem.enums.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    @Autowired
    private WaterProductService productService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private ReturnService returnService;

    public DashboardData getDashboardData() {
        DashboardData data = new DashboardData();

        // 总产品数
        data.setTotalProducts(productService.getAllProducts().size());

        // 低库存产品数
        data.setLowStockCount(productService.getLowStockProducts().size());

        // 低库存产品列表
        data.setLowStockProducts(productService.getLowStockProducts());

        // 今日采购数（简化版 - 实际应该按日期查询）
        data.setTodayPurchases(purchaseService.getAllPurchases().size());

        // 今日退货数（简化版 - 实际应该按日期查询）
        data.setTodayReturns(returnService.findAll().size());

        return data;
    }

    // 仪表板数据封装类
    public static class DashboardData {
        private int totalProducts;
        private int lowStockCount;
        private int todayPurchases;
        private int todayReturns;
        private Object lowStockProducts; // 实际类型是 List<WaterProduct>

        // getters and setters
        public int getTotalProducts() {
            return totalProducts;
        }

        public void setTotalProducts(int totalProducts) {
            this.totalProducts = totalProducts;
        }

        public int getLowStockCount() {
            return lowStockCount;
        }

        public void setLowStockCount(int lowStockCount) {
            this.lowStockCount = lowStockCount;
        }

        public int getTodayPurchases() {
            return todayPurchases;
        }

        public void setTodayPurchases(int todayPurchases) {
            this.todayPurchases = todayPurchases;
        }

        public int getTodayReturns() {
            return todayReturns;
        }

        public void setTodayReturns(int todayReturns) {
            this.todayReturns = todayReturns;
        }

        public Object getLowStockProducts() {
            return lowStockProducts;
        }

        public void setLowStockProducts(Object lowStockProducts) {
            this.lowStockProducts = lowStockProducts;
        }
    }
}