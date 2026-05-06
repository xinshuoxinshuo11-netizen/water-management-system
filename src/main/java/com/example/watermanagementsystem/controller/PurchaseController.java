package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.PurchaseRecord;
import com.example.watermanagementsystem.enums.service.PurchaseService;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/purchases")
public class PurchaseController {

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private WaterProductService productService;

    // 显示采购录入页面
    @GetMapping("/add")
    public String showPurchaseForm(Model model) {
        try {
            model.addAttribute("products", productService.getAllProducts());
        } catch (Exception e) {
            model.addAttribute("products", new ArrayList<>());
        }
        return "purchase/add";
    }

    // 提交采购信息
    @PostMapping("/add")
    public String addPurchase(@RequestParam Long productId,
                              @RequestParam Integer purchaseQuantity,
                              @RequestParam BigDecimal unitPrice,
                              @RequestParam(required = false) String supplierName,
                              @RequestParam(required = false) String purchaseDate,
                              @RequestParam(required = false) String operator,
                              @RequestParam(required = false) String remark) {

        try {
            PurchaseRecord purchaseRecord = new PurchaseRecord();
            purchaseRecord.setProduct(productService.getProductById(productId));
            purchaseRecord.setPurchaseQuantity(purchaseQuantity);
            purchaseRecord.setUnitPrice(unitPrice);
            purchaseRecord.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(purchaseQuantity)));
            purchaseRecord.setSupplierName(supplierName);

            if (purchaseDate != null && !purchaseDate.isEmpty()) {
                purchaseRecord.setPurchaseDate(LocalDate.parse(purchaseDate));
            } else {
                purchaseRecord.setPurchaseDate(LocalDate.now());
            }

            purchaseRecord.setOperator(operator);
            purchaseRecord.setRemark(remark);
            purchaseRecord.setCreateTime(LocalDateTime.now());

            purchaseService.addPurchase(purchaseRecord);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/purchases/list";
    }

    // 显示采购记录列表 - 修复：确保返回有效数据
    @GetMapping("/list")
    public String listPurchases(Model model) {
        try {
            List<PurchaseRecord> purchases = purchaseService.getAllPurchases();
            if (purchases == null) {
                purchases = new ArrayList<>();
            }
            model.addAttribute("purchases", purchases);
        } catch (Exception e) {
            model.addAttribute("purchases", new ArrayList<>());
        }
        return "purchase/list";
    }

    // 删除采购记录
    @GetMapping("/delete/{id}")
    public String deletePurchase(@PathVariable Long id) {
        try {
            purchaseService.deletePurchase(id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/purchases/list";
    }

    // 查看采购详情
    @GetMapping("/view/{id}")
    public String viewPurchase(@PathVariable Long id, Model model) {
        try {
            PurchaseRecord purchase = purchaseService.getPurchaseById(id);
            if (purchase == null) {
                return "redirect:/purchases/list?error=采购记录不存在";
            }
            model.addAttribute("purchase", purchase);
            return "purchase/view";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/purchases/list?error=获取采购详情失败";
        }
    }
}