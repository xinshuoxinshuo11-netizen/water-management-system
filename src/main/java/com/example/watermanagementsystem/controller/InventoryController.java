package com.example.watermanagementsystem.controller;


import com.example.watermanagementsystem.entity.InventoryLog;
import com.example.watermanagementsystem.entity.WaterProduct;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import com.example.watermanagementsystem.repository.InventoryLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/inventory")
public class InventoryController {

    @Autowired
    private InventoryLogRepository inventoryLogRepository;

    @Autowired
    private WaterProductService productService;

    @GetMapping("/list")
    public String listInventoryLogs(Model model,
                                    @RequestParam(required = false) Long productId,
                                    @RequestParam(required = false) String logType,
                                    @RequestParam(required = false) String operator) {
        List<InventoryLog> logs;
        if (productId != null) {
            logs = inventoryLogRepository.findByProductIdOrderByCreateTimeDesc(productId);
        } else if (logType != null) {
            logs = inventoryLogRepository.findByLogTypeOrderByCreateTimeDesc(logType);
        } else if (operator != null) {
            logs = inventoryLogRepository.findByOperatorOrderByCreateTimeDesc(operator);
        } else {
            logs = inventoryLogRepository.findAll();
        }

        model.addAttribute("logs", logs);
        model.addAttribute("products", productService.getAllProducts());
        return "inventory/list";
    }

    @GetMapping("/statistics")
    public String showStatistics(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        model.addAttribute("lowStockProducts", productService.getLowStockProducts());
        return "inventory/statistics";
    }

}
