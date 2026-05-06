package com.example.watermanagementsystem.enums.service.impl;

import com.example.watermanagementsystem.entity.ReturnRecord;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.repository.ReturnRecordRepository;
import com.example.watermanagementsystem.enums.service.ReturnService;
import com.example.watermanagementsystem.enums.service.SaleService;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReturnServiceImpl implements ReturnService {
    private static final Logger log = LoggerFactory.getLogger(ReturnServiceImpl.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private ReturnRecordRepository returnRecordRepository;

    @Autowired
    private SaleService saleService;

    @Autowired
    private WaterProductService waterProductService;

    @Override
    @Transactional
    public ReturnRecord save(ReturnRecord returnRecord) {
        try {
            // 自动计算总金额
            if (returnRecord.getReturnQuantity() != null && returnRecord.getUnitPrice() != null) {
                BigDecimal total = returnRecord.getUnitPrice()
                        .multiply(BigDecimal.valueOf(returnRecord.getReturnQuantity()));
                returnRecord.setTotalAmount(total);
            }

            // 保存退货记录
            ReturnRecord saved = returnRecordRepository.save(returnRecord);
            log.info("退货记录保存成功，单号: {}", saved.getReturnNo());
            return saved;
        } catch (Exception e) {
            log.error("保存退货记录失败", e);
            throw new RuntimeException("保存退货记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ReturnRecord update(ReturnRecord returnRecord) {
        try {
            ReturnRecord existing = findById(returnRecord.getId());

            // 更新字段
            existing.setProduct(returnRecord.getProduct());
            existing.setSaleRecord(returnRecord.getSaleRecord()); // 关联销售单
            existing.setReturnQuantity(returnRecord.getReturnQuantity());
            existing.setUnitPrice(returnRecord.getUnitPrice());
            existing.setReturnDate(returnRecord.getReturnDate());
            existing.setReason(returnRecord.getReason());
            existing.setOperator(returnRecord.getOperator());
            existing.setRemark(returnRecord.getRemark());

            // 重新计算总金额
            BigDecimal total = existing.getUnitPrice()
                    .multiply(BigDecimal.valueOf(existing.getReturnQuantity()));
            existing.setTotalAmount(total);

            ReturnRecord updated = returnRecordRepository.save(existing);
            log.info("退货记录更新成功，ID: {}", updated.getId());
            return updated;
        } catch (Exception e) {
            log.error("更新退货记录失败", e);
            throw new RuntimeException("更新退货记录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteReturn(Long id) {
        try {
            if (!returnRecordRepository.existsById(id)) {
                throw new RuntimeException("退货记录不存在，ID: " + id);
            }
            returnRecordRepository.deleteById(id);
            log.info("退货记录删除成功，ID: {}", id);
        } catch (Exception e) {
            log.error("删除退货记录失败", e);
            throw new RuntimeException("删除退货记录失败: " + e.getMessage());
        }
    }

    @Override
    public ReturnRecord findById(Long id) {
        return returnRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("退货记录不存在，ID: " + id));
    }

    @Override
    public List<ReturnRecord> findAll() {
        return returnRecordRepository.findAll();
    }

    @Override
    public List<ReturnRecord> getReturnsByReturnNo(String returnNo) {
        return returnRecordRepository.findByReturnNoContaining(returnNo);
    }

    @Override
    public List<ReturnRecord> getReturnsByProductId(Long productId) {
        return returnRecordRepository.findByProductId(productId);
    }

    @Override
    public List<ReturnRecord> getReturnsByDateRange(String startDate, String endDate) {
        try {
            LocalDate start = LocalDate.parse(startDate, DATE_FORMATTER);
            LocalDate end = LocalDate.parse(endDate, DATE_FORMATTER);
            return returnRecordRepository.findByReturnDateBetween(start, end);
        } catch (Exception e) {
            log.error("按日期范围查询失败", e);
            throw new RuntimeException("日期格式错误，要求 yyyy-MM-dd");
        }
    }

    // 核心新增：校验退货数量是否合法
    @Override
    public boolean checkReturnQuantity(Long saleId, Integer returnQuantity) {
        try {
            // 1. 校验销售单存在
            SaleRecord sale = saleService.getSaleById(saleId);
            if (sale == null) {
                return false;
            }

            // 2. 校验退货数量 > 0
            if (returnQuantity <= 0) {
                return false;
            }

            // 3. 计算已退数量
            Integer returned = getReturnedQuantityBySaleId(saleId);
            returned = returned == null ? 0 : returned;

            // 4. 校验：已退数量 + 本次退货 ≤ 销售数量
            return (returned + returnQuantity) <= sale.getSaleQuantity();
        } catch (Exception e) {
            log.error("校验退货数量失败", e);
            return false;
        }
    }

    // 核心新增：获取销售单已退数量
    @Override
    public Integer getReturnedQuantityBySaleId(Long saleId) {
        return returnRecordRepository.sumReturnQuantityBySaleId(saleId);
    }
}