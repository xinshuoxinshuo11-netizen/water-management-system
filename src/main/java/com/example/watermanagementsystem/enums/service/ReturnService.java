package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.entity.ReturnRecord;
import com.example.watermanagementsystem.entity.SaleRecord;

import java.time.LocalDate;
import java.util.List;

public interface ReturnService {
    // 基础CRUD
    ReturnRecord save(ReturnRecord returnRecord);
    ReturnRecord update(ReturnRecord returnRecord);
    void deleteReturn(Long id);
    ReturnRecord findById(Long id);
    List<ReturnRecord> findAll();

    // 查询方法
    List<ReturnRecord> getReturnsByReturnNo(String returnNo);
    List<ReturnRecord> getReturnsByProductId(Long productId);
    List<ReturnRecord> getReturnsByDateRange(String startDate, String endDate);

    // 核心新增：销售单关联校验
    boolean checkReturnQuantity(Long saleId, Integer returnQuantity);
    Integer getReturnedQuantityBySaleId(Long saleId);
}