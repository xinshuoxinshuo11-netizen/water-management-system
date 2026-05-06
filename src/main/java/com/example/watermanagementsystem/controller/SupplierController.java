package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.Supplier;

import com.example.watermanagementsystem.enums.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {
    @Autowired
    private SupplierService supplierService;

    // 供应商列表
    @GetMapping("/list")
    public String listSuppliers(Model model,
                                @RequestParam(required = false) String success,
                                @RequestParam(required = false) String error,
                                @RequestParam(required = false) String supplierCode,
                                @RequestParam(required = false) String name,
                                @RequestParam(required = false) String contactPerson,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) Boolean isActive) {
        try {
            List<Supplier> suppliers = supplierService.searchSuppliers(
                    supplierCode, name, contactPerson, phone, isActive);
            model.addAttribute("suppliers", suppliers);
            model.addAttribute("success", success);
            model.addAttribute("error", error);
        } catch (Exception e) {
            model.addAttribute("error", "查询供应商失败：" + e.getMessage());
            model.addAttribute("suppliers", new ArrayList<>());
        }
        return "supplier/list";
    }

    // 显示添加表单
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("supplier", new Supplier());
        return "supplier/add";
    }

    // 添加供应商
    @PostMapping("/add")
    public String addSupplier(@ModelAttribute Supplier supplier) {
        try {
            supplier.setCreateTime(LocalDateTime.now());
            supplier.setUpdateTime(LocalDateTime.now());
            supplierService.saveSupplier(supplier);
            return "redirect:/suppliers/list?success=" +
                    UriUtils.encode("供应商添加成功！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/suppliers/list?error=" +
                    UriUtils.encode("添加失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 显示编辑表单
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        try {
            Supplier supplier = supplierService.getSupplierById(id)
                    .orElseThrow(() -> new RuntimeException("供应商不存在"));
            model.addAttribute("supplier", supplier);
            return "supplier/edit";
        } catch (Exception e) {
            return "redirect:/suppliers/list?error=" +
                    UriUtils.encode("编辑失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 更新供应商
    @PostMapping("/update")
    public String updateSupplier(@ModelAttribute Supplier supplier) {
        try {
            supplier.setUpdateTime(LocalDateTime.now());
            supplierService.saveSupplier(supplier);
            return "redirect:/suppliers/list?success=" +
                    UriUtils.encode("供应商更新成功！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/suppliers/list?error=" +
                    UriUtils.encode("更新失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 查看供应商详情
    @GetMapping("/view/{id}")
    public String viewSupplier(@PathVariable Long id, Model model) {
        try {
            Supplier supplier = supplierService.getSupplierById(id)
                    .orElseThrow(() -> new RuntimeException("供应商不存在"));
            model.addAttribute("supplier", supplier);
            return "supplier/view";
        } catch (Exception e) {
            return "redirect:/suppliers/list?error=" +
                    UriUtils.encode("查看失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 删除供应商
    @GetMapping("/delete/{id}")
    public String deleteSupplier(@PathVariable Long id) {
        try {
            supplierService.deleteSupplier(id);
            return "redirect:/suppliers/list?success=" +
                    UriUtils.encode("供应商删除成功！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "redirect:/suppliers/list?error=" +
                    UriUtils.encode("删除失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // API接口：获取所有供应商（供AJAX调用）
    @GetMapping("/api/all")
    @ResponseBody
    public List<Supplier> getAllSuppliersApi() {
        return supplierService.getAllSuppliers();
    }
}
