package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.entity.PurchaseRecord;
import java.util.List;

public interface PurchaseService {

    PurchaseRecord addPurchase(PurchaseRecord purchaseRecord);

    PurchaseRecord getPurchaseById(Long id);

    List<PurchaseRecord> getAllPurchases();

    List<PurchaseRecord> getPurchasesByProductId(Long productId);

    void deletePurchase(Long id);
}