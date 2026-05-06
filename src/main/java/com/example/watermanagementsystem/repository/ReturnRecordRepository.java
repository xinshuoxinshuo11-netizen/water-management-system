package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.ReturnRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReturnRecordRepository extends JpaRepository<ReturnRecord, Long> {

    // 基础查询
    List<ReturnRecord> findByReturnNoContaining(String returnNo);
    List<ReturnRecord> findByProductId(Long productId);
    List<ReturnRecord> findByReturnDateBetween(LocalDate startDate, LocalDate endDate);

    // 按日期范围查询（字符串参数）
    @Query("SELECT r FROM ReturnRecord r WHERE r.returnDate BETWEEN CAST(:startDate AS date) AND CAST(:endDate AS date)")
    List<ReturnRecord> findByReturnDateBetweenString(@Param("startDate") String startDate,
                                                     @Param("endDate") String endDate);

    // 核心新增：统计销售单已退数量
    @Query("SELECT SUM(r.returnQuantity) FROM ReturnRecord r WHERE r.saleRecord.id = :saleId")
    Integer sumReturnQuantityBySaleId(@Param("saleId") Long saleId);

    // 核心新增：按销售单查询退货记录
    List<ReturnRecord> findBySaleRecordId(Long saleId);
}