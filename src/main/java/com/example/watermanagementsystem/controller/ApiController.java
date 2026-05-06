package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.WaterProduct;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private WaterProductService productService;

    // 获取所有产品（供AJAX调用）
    @GetMapping("/products/all")
    public List<WaterProduct> getAllProducts() {
        return productService.getAllProducts();
    }

    // 获取低库存产品
    @GetMapping("/products/low-stock")
    public List<WaterProduct> getLowStockProducts() {
        return productService.getLowStockProducts();
    }
}