package com.example.watermanagementsystem.enums.service.impl;

import com.example.watermanagementsystem.entity.PurchaseRecord;
import com.example.watermanagementsystem.enums.service.SupplierService;
import com.example.watermanagementsystem.repository.PurchaseRecordRepository;
import com.example.watermanagementsystem.enums.service.PurchaseService;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.watermanagementsystem.entity.Supplier;

import java.util.List;

@Service
public class PurchaseServiceImpl implements PurchaseService {

    @Autowired
    private PurchaseRecordRepository purchaseRecordRepository;

    @Autowired
    private WaterProductService productService;


    @Autowired
    private SupplierService supplierService;  // 新增：供应商服务

    @Override
    @Transactional
    public PurchaseRecord addPurchase(PurchaseRecord purchaseRecord) {
        // 验证供应商是否存在（如果设置了供应商）
        if (purchaseRecord.getSupplier() != null && purchaseRecord.getSupplier().getId() != null) {
            Supplier supplier = supplierService.getSupplierById(purchaseRecord.getSupplier().getId())
                    .orElseThrow(() -> new RuntimeException("供应商不存在，ID: " + purchaseRecord.getSupplier().getId()));
            purchaseRecord.setSupplier(supplier);
            purchaseRecord.setSupplierName(supplier.getName()); // 保持冗余字段
        }

        // 验证采购数量
        if (purchaseRecord.getPurchaseQuantity() == null || purchaseRecord.getPurchaseQuantity() <= 0) {
            throw new RuntimeException("采购数量必须大于0");
        }

        // 验证单价
        if (purchaseRecord.getUnitPrice() == null || purchaseRecord.getUnitPrice().doubleValue() <= 0) {
            throw new RuntimeException("采购单价必须大于0");
        }

        // 自动计算总金额（如果未设置）
        if (purchaseRecord.getTotalAmount() == null) {
            purchaseRecord.calculateTotalAmount();
        }

        // 保存采购记录
        PurchaseRecord savedRecord = purchaseRecordRepository.save(purchaseRecord);

        // 更新商品库存
        productService.updateStock(
                purchaseRecord.getProduct().getId(),
                purchaseRecord.getPurchaseQuantity()
        );

        return savedRecord;
    }

    @Override
    public PurchaseRecord getPurchaseById(Long id) {
        return purchaseRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("采购记录不存在"));
    }

    @Override
    public List<PurchaseRecord> getAllPurchases() {
        return purchaseRecordRepository.findAll();
    }

    @Override
    public List<PurchaseRecord> getPurchasesByProductId(Long productId) {
        return purchaseRecordRepository.findByProductId(productId);
    }

    @Override
    @Transactional
    public void deletePurchase(Long id) {
        PurchaseRecord purchase = getPurchaseById(id);

        // 恢复商品库存（删除采购时减少库存）
        productService.updateStock(
                purchase.getProduct().getId(),
                -purchase.getPurchaseQuantity()
        );

        purchaseRecordRepository.deleteById(id);
    }

}