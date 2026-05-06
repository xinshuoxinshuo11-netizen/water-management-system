package com.example.watermanagementsystem.controller;

import com.example.watermanagementsystem.enums.service.DataFixService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fix")
public class DataFixController {

    @Autowired
    private DataFixService dataFixService;

    @GetMapping("/customer-stats")
    public ResponseEntity<String> fixCustomerStats() {
        try {
            String result = dataFixService.fixAllCustomerStats();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("修复失败: " + e.getMessage());
        }
    }
}