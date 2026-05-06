package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.WaterProduct;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/products")
public class WaterProductController {

    @Autowired
    private WaterProductService productService;

    @GetMapping
    public String listProducts(Model model) {
        List<WaterProduct> products = productService.getAllProducts();
        model.addAttribute("products", products);
        model.addAttribute("lowStockProducts", productService.getLowStockProducts());
        return "product/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new WaterProduct());
        return "product/add";
    }

    @PostMapping("/add")
    public String addProduct(@RequestParam String productCode,
                             @RequestParam String productName,
                             @RequestParam(required = false) String brand,
                             @RequestParam(required = false) String specification,
                             @RequestParam BigDecimal purchasePrice,
                             @RequestParam BigDecimal sellingPrice,
                             @RequestParam(defaultValue = "0") Integer stockQuantity,
                             @RequestParam(defaultValue = "10") Integer minStock) {

        WaterProduct product = new WaterProduct();
        product.setProductCode(productCode);
        product.setProductName(productName);
        product.setBrand(brand);
        product.setSpecification(specification);
        product.setPurchasePrice(purchasePrice);
        product.setSellingPrice(sellingPrice);
        product.setStockQuantity(stockQuantity);
        product.setMinStock(minStock);
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());

        productService.addProduct(product);
        return "redirect:/products";
    }

    // ===== 添加编辑功能 =====
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            WaterProduct product = productService.getProductById(id);
            model.addAttribute("product", product);
            return "product/edit";
        } catch (Exception e) {
            return "redirect:/products?error=产品不存在";
        }
    }

    @PostMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id,
                              @RequestParam String productCode,
                              @RequestParam String productName,
                              @RequestParam(required = false) String brand,
                              @RequestParam(required = false) String specification,
                              @RequestParam BigDecimal purchasePrice,
                              @RequestParam BigDecimal sellingPrice,
                              @RequestParam Integer stockQuantity,
                              @RequestParam Integer minStock) {

        WaterProduct product = new WaterProduct();
        product.setProductCode(productCode);
        product.setProductName(productName);
        product.setBrand(brand);
        product.setSpecification(specification);
        product.setPurchasePrice(purchasePrice);
        product.setSellingPrice(sellingPrice);
        product.setStockQuantity(stockQuantity);
        product.setMinStock(minStock);
        product.setUpdateTime(LocalDateTime.now());

        productService.updateProduct(id, product);
        return "redirect:/products";
    }

    @GetMapping("/search")
    public String searchProducts(@RequestParam(required = false) String productCode,
                                 @RequestParam(required = false) String productName,
                                 @RequestParam(required = false) String brand,
                                 Model model) {
        List<WaterProduct> products = productService.searchProducts(productCode, productName, brand);
        model.addAttribute("products", products);
        return "product/list";
    }

    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/products";
    }

    @GetMapping("/api/all")
    @ResponseBody
    public List<WaterProduct> getAllProductsApi() {
        return productService.getAllProducts();
    }

    @GetMapping("/view/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        try {
            WaterProduct product = productService.getProductById(id);
            model.addAttribute("product", product);
            return "product/view";
        } catch (Exception e) {
            return "redirect:/products?error=" +
                    URLEncoder.encode("产品不存在：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }



}