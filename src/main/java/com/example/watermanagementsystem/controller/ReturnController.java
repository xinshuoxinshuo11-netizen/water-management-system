package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.entity.ReturnRecord;
import com.example.watermanagementsystem.entity.SaleRecord;
import com.example.watermanagementsystem.enums.service.ReturnService;
import com.example.watermanagementsystem.enums.service.SaleService;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/returns")
public class ReturnController {
    private static final Logger log = LoggerFactory.getLogger(ReturnController.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private ReturnService returnService;

    @Autowired
    private WaterProductService waterProductService;

    @Autowired
    private SaleService saleService;
    // 退货列表页（无需修改，问题在私有查询方法）
    @GetMapping("/list")
    public String list(Model model,
                       @RequestParam(required = false) String success,
                       @RequestParam(required = false) String error,
                       @RequestParam(required = false) String queryReturnNo,
                       @RequestParam(required = false) Long queryProductId,
                       @RequestParam(required = false) String queryStartDate,
                       @RequestParam(required = false) String queryEndDate,
                       @RequestParam(required = false) String queryOperator) {
        try {
            List<ReturnRecord> returns;
            if (queryReturnNo != null || queryProductId != null || queryStartDate != null || queryEndDate != null || queryOperator != null) {
                returns = queryReturnRecords(queryReturnNo, queryProductId, queryStartDate, queryEndDate, queryOperator);
            } else {
                returns = returnService.findAll();
            }

            model.addAttribute("returns", returns);
            model.addAttribute("products", waterProductService.getAllProducts());
            model.addAttribute("success", success);
            model.addAttribute("error", error);
            model.addAttribute("queryReturnNo", queryReturnNo);
            model.addAttribute("queryProductId", queryProductId);
            model.addAttribute("queryStartDate", queryStartDate);
            model.addAttribute("queryEndDate", queryEndDate);
            model.addAttribute("queryOperator", queryOperator);
        } catch (Exception e) {
            log.error("查询退货列表失败", e);
            model.addAttribute("error", "查询列表失败：" + e.getMessage());
        }
        return "returns/list";
    }

    // 修复后的私有查询方法
    private List<ReturnRecord> queryReturnRecords(String returnNo, Long productId, String startDate, String endDate, String operator) {
        // 核心修复1：初始化result为全量数据，避免null导致后续过滤失效
        List<ReturnRecord> result = returnService.findAll();

        // 1. 按退货单号过滤
        if (returnNo != null && !returnNo.isEmpty()) {
            List<ReturnRecord> noRecords = returnService.getReturnsByReturnNo(returnNo);
            // 修复2：用ID匹配替代contains（避免equals问题）
            result = filterByList(result, noRecords);
        }

        // 2. 按产品ID过滤
        if (productId != null) {
            List<ReturnRecord> productRecords = returnService.getReturnsByProductId(productId);
            result = filterByList(result, productRecords);
        }

        // 3. 按日期范围过滤
        if (startDate != null && endDate != null && !startDate.isEmpty() && !endDate.isEmpty()) {
            try {
                List<ReturnRecord> dateRangeRecords = returnService.getReturnsByDateRange(startDate, endDate);
                result = filterByList(result, dateRangeRecords);
            } catch (Exception e) {
                log.error("按日期范围查询失败", e);
                throw new RuntimeException("日期查询失败：" + e.getMessage());
            }
        }

        // 4. 按操作员过滤（核心修复3：移除result!=null判断，确保一定会执行）
        if (operator != null && !operator.isEmpty()) {
            // 修复4：处理operator为null的情况，避免空指针
            String finalOperator = operator.trim().toLowerCase();
            result = result.stream()
                    .filter(record -> {
                        // 记录的操作员为空 → 不匹配
                        if (record.getOperator() == null) {
                            return false;
                        }
                        // 忽略大小写模糊匹配
                        return record.getOperator().trim().toLowerCase().contains(finalOperator);
                    })
                    .collect(Collectors.toList());
        }

        return result;
    }

    // 新增：通用的列表过滤方法（按ID匹配，替代contains）
    private List<ReturnRecord> filterByList(List<ReturnRecord> source, List<ReturnRecord> filterList) {
        if (source == null || source.isEmpty() || filterList == null || filterList.isEmpty()) {
            return Collections.emptyList();
        }
        // 提取过滤列表的ID集合
        Set<Long> filterIds = filterList.stream()
                .map(ReturnRecord::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        // 按ID过滤源列表
        return source.stream()
                .filter(record -> filterIds.contains(record.getId()))
                .collect(Collectors.toList());
    }
    // 新增退货页（关联销售单）
    @GetMapping("/add")
    public String add(Model model,
                      @RequestParam(required = false) String error,
                      @RequestParam(required = false) Long saleId) {
        try {
            ReturnRecord returnRecord = new ReturnRecord();

            // 预填销售单信息
            if (saleId != null) {
                SaleRecord sale = saleService.getSaleById(saleId);
                returnRecord.setSaleRecord(sale);
                returnRecord.setProduct(sale.getProduct());
                returnRecord.setUnitPrice(sale.getUnitPrice());
            }

            // 查询所有销售单（供下拉选择）
            List<SaleRecord> saleRecords = saleService.getAllSales();

            model.addAttribute("returnRecord", returnRecord);
            model.addAttribute("products", waterProductService.getAllProducts());
            model.addAttribute("saleRecords", saleRecords);
            model.addAttribute("errorMsg", error);
            model.addAttribute("today", LocalDate.now().format(DATE_FORMATTER));
        } catch (Exception e) {
            log.error("加载新增退货页面失败", e);
            model.addAttribute("errorMsg", "加载失败：" + e.getMessage());
        }
        return "returns/add";
    }

    // 保存退货（核心修复：自动填充productId + 完善校验）
    @PostMapping("/save")
    public String saveReturn(
            @RequestParam Long saleId,  // 销售单ID（必填）
            @RequestParam(required = false) Long productId, // 改为非必填
            @RequestParam Integer returnQuantity,
            @RequestParam BigDecimal unitPrice,
            @RequestParam String returnDate,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String remark) {
        try {
            // 1. 基础校验
            if (returnQuantity <= 0) {
                return redirectToAddWithError("退货数量必须大于0！", saleId);
            }
            if (unitPrice.compareTo(BigDecimal.ZERO) <= 0) {
                return redirectToAddWithError("单价必须大于0！", saleId);
            }
            LocalDate returnDateLocal;
            try {
                returnDateLocal = LocalDate.parse(returnDate, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                return redirectToAddWithError("日期格式错误！请选择 yyyy-MM-dd 格式", saleId);
            }
            // 2. 销售单关联校验 & 自动填充productId
            SaleRecord sale = saleService.getSaleById(saleId);
            if (sale == null) {
                return redirectToAddWithError("销售单不存在！", saleId);
            }
            // 自动填充productId（优先使用销售单的产品ID）
            Long finalProductId = (productId != null) ? productId : sale.getProduct().getId();
            // 校验产品匹配（必须与销售单产品一致）
            if (!finalProductId.equals(sale.getProduct().getId())) {
                return redirectToAddWithError("退货产品与销售单产品不一致！", saleId);
            }
            // 校验退货数量
            boolean isValidQuantity = returnService.checkReturnQuantity(saleId, returnQuantity);
            if (!isValidQuantity) {
                Integer returned = returnService.getReturnedQuantityBySaleId(saleId);
                returned = returned == null ? 0 : returned;
                String errorMsg = String.format("退货数量超出范围！该销售单已售%d，已退%d，可退%d",
                        sale.getSaleQuantity(), returned, sale.getSaleQuantity() - returned);
                return redirectToAddWithError(errorMsg, saleId);
            }
            // 3. 封装退货记录
            ReturnRecord returnRecord = new ReturnRecord();
            returnRecord.setSaleRecord(sale);
            returnRecord.setProduct(waterProductService.getProductById(finalProductId)); // 确保产品存在
            returnRecord.setReturnQuantity(returnQuantity);
            returnRecord.setUnitPrice(unitPrice);
            returnRecord.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(returnQuantity))); // 手动计算总金额
            returnRecord.setReturnDate(returnDateLocal);
            returnRecord.setReason(reason);
            returnRecord.setOperator(operator);
            returnRecord.setRemark(remark);
            returnRecord.setCreateTime(LocalDateTime.now());
            // 4. 保存记录
            returnService.save(returnRecord);
            String successMsg = "退货记录新增成功！单号：" + returnRecord.getReturnNo();
            return "redirect:/returns/list?success=" + UriUtils.encode(successMsg, StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("保存退货记录失败", e);
            return redirectToAddWithError("保存失败：" + e.getMessage(), saleId);
        }
    }

    // 编辑退货页
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model,
                       @RequestParam(required = false) String error) {
        try {
            ReturnRecord returnRecord = returnService.findById(id);
            List<SaleRecord> saleRecords = saleService.getAllSales();

            model.addAttribute("returnRecord", returnRecord);
            model.addAttribute("products", waterProductService.getAllProducts());
            model.addAttribute("saleRecords", saleRecords);
            model.addAttribute("error", error);
        } catch (Exception e) {
            log.error("加载编辑页面失败", e);
            return "redirect:/returns/list?error=" + UriUtils.encode("加载失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
        return "returns/edit";
    }

    // 更新退货
    @PostMapping("/update")
    public String update(
            @RequestParam Long id,
            @RequestParam Long saleId,
            @RequestParam(required = false) Long productId,
            @RequestParam Integer returnQuantity,
            @RequestParam BigDecimal unitPrice,
            @RequestParam String returnDate,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String remark) {
        try {
            ReturnRecord returnRecord = returnService.findById(id);

            // 1. 基础校验
            if (returnQuantity <= 0) {
                return "redirect:/returns/list?error=" + UriUtils.encode("退货数量必须大于0！", StandardCharsets.UTF_8);
            }

            LocalDate returnDateLocal;
            try {
                returnDateLocal = LocalDate.parse(returnDate, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                return "redirect:/returns/list?error=" + UriUtils.encode("日期格式错误！", StandardCharsets.UTF_8);
            }

            // 2. 销售单关联校验
            SaleRecord sale = saleService.getSaleById(saleId);
            if (sale == null) {
                return "redirect:/returns/list?error=" + UriUtils.encode("销售单不存在！", StandardCharsets.UTF_8);
            }

            // 自动填充productId
            Long finalProductId = (productId != null) ? productId : sale.getProduct().getId();
            if (!finalProductId.equals(sale.getProduct().getId())) {
                return "redirect:/returns/list?error=" + UriUtils.encode("退货产品与销售单产品不一致！", StandardCharsets.UTF_8);
            }

            // 校验退货数量（排除当前记录）
            Integer currentReturned = returnRecord.getReturnQuantity();
            Integer totalReturned = returnService.getReturnedQuantityBySaleId(saleId);
            totalReturned = totalReturned == null ? 0 : totalReturned;
            totalReturned -= currentReturned;

            if ((totalReturned + returnQuantity) > sale.getSaleQuantity()) {
                String errorMsg = String.format("退货数量超出范围！该销售单可退%d", sale.getSaleQuantity() - totalReturned);
                return "redirect:/returns/list?error=" + UriUtils.encode(errorMsg, StandardCharsets.UTF_8);
            }

            // 3. 更新退货记录
            returnRecord.setSaleRecord(sale);
            returnRecord.setProduct(waterProductService.getProductById(finalProductId));
            returnRecord.setReturnQuantity(returnQuantity);
            returnRecord.setUnitPrice(unitPrice);
            returnRecord.setTotalAmount(unitPrice.multiply(BigDecimal.valueOf(returnQuantity)));
            returnRecord.setReturnDate(returnDateLocal);
            returnRecord.setReason(reason);
            returnRecord.setOperator(operator);
            returnRecord.setRemark(remark);

            returnService.update(returnRecord);

            return "redirect:/returns/list?success=" + UriUtils.encode("退货记录更新成功！", StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("更新退货记录失败", e);
            return "redirect:/returns/list?error=" + UriUtils.encode("更新失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 查看退货详情
    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        try {
            ReturnRecord returnRecord = returnService.findById(id);
            model.addAttribute("returnRecord", returnRecord);
            return "returns/view";
        } catch (Exception e) {
            log.error("查看退货记录失败", e);
            return "redirect:/returns/list?error=" + UriUtils.encode("查看失败：" + e.getMessage(), StandardCharsets.UTF_8);
        }
    }

    // 删除退货
    @PostMapping("/delete/{id}")
    @ResponseBody
    public ApiResponse delete(@PathVariable Long id) {
        try {
            returnService.deleteReturn(id);
            return new ApiResponse(200, "success", null);
        } catch (Exception e) {
            log.error("删除退货记录失败", e);
            return new ApiResponse(400, e.getMessage(), null);
        }
    }

    // 辅助方法：重定向到新增页并携带错误信息
    private String redirectToAddWithError(String error, Long saleId) {
        StringBuilder redirect = new StringBuilder("redirect:/returns/add?error=");
        redirect.append(UriUtils.encode(error, StandardCharsets.UTF_8));
        if (saleId != null) {
            redirect.append("&saleId=").append(saleId);
        }
        return redirect.toString();
    }

    // 响应实体类
    public static class ApiResponse {
        private int code;
        private String msg;
        private Object data;

        public ApiResponse(int code, String msg, Object data) {
            this.code = code;
            this.msg = msg;
            this.data = data;
        }

        // Getter & Setter
        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }
        public String getMsg() { return msg; }
        public void setMsg(String msg) { this.msg = msg; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}