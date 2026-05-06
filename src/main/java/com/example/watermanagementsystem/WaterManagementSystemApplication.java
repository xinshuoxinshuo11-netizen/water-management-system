package com.example.watermanagementsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WaterManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(WaterManagementSystemApplication.class, args);

        // 打印启动成功信息
        System.out.println("==========================================");
        System.out.println("纯净水进销存管理系统启动成功！");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("数据库地址: " + System.getProperty("spring.datasource.url"));
        System.out.println("==========================================");
    }
}