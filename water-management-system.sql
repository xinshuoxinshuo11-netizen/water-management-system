/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80041 (8.0.41)
 Source Host           : localhost:3306
 Source Schema         : water-management-system

 Target Server Type    : MySQL
 Target Server Version : 80041 (8.0.41)
 File Encoding         : 65001

 Date: 06/05/2026 15:20:45
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for customer
-- ----------------------------
DROP TABLE IF EXISTS `customer`;
CREATE TABLE `customer`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `contact_person` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `customer_code` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `customer_type` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `points` int NULL DEFAULT NULL,
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `total_purchase_amount` decimal(10, 2) NULL DEFAULT NULL,
  `total_purchase_times` int NULL DEFAULT NULL,
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_114lxb57nwilrwigcoi6nm3ln`(`customer_code` ASC) USING BTREE,
  UNIQUE INDEX `UK_o3uty20c6csmx5y4uk2tc5r4m`(`phone` ASC) USING BTREE,
  INDEX `idx_customer_phone`(`phone` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of customer
-- ----------------------------
INSERT INTO `customer` VALUES (1, '', '庞璐璐', '2025-12-24 12:24:03', 'CUST001', '个人客户', '', '庞璐璐', '18141371866', 74, '', 74.00, 2, '2025-12-25 19:51:39');

-- ----------------------------
-- Table structure for inventory_log
-- ----------------------------
DROP TABLE IF EXISTS `inventory_log`;
CREATE TABLE `inventory_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL COMMENT '产品ID',
  `log_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作类型: PURCHASE-采购入库, SALE-销售出库, RETURN-退货入库, ADJUST-库存调整',
  `quantity_change` int NOT NULL COMMENT '数量变化（正数增加，负数减少）',
  `previous_quantity` int NOT NULL COMMENT '变化前库存',
  `current_quantity` int NOT NULL COMMENT '变化后库存',
  `reference_id` bigint NULL DEFAULT NULL COMMENT '关联单据ID',
  `reference_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '关联单据类型',
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作员',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '原因说明',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE,
  INDEX `idx_log_type`(`log_type` ASC) USING BTREE,
  INDEX `idx_reference`(`reference_type` ASC, `reference_id` ASC) USING BTREE,
  CONSTRAINT `inventory_log_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `water_product` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '库存操作记录' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of inventory_log
-- ----------------------------
INSERT INTO `inventory_log` VALUES (1, 1, 'PURCHASE', 50, 219, 269, 4, 'PURCHASE_RECORD', '张三', NULL, NULL, '2025-12-26 00:30:18');
INSERT INTO `inventory_log` VALUES (2, 2, 'SALE', -10, 30, 20, 5, 'SALE_RECORD', '李四', NULL, NULL, '2025-12-26 00:30:26');
INSERT INTO `inventory_log` VALUES (3, 3, 'RETURN', 5, 91, 96, 13, 'RETURN_RECORD', '王五', NULL, NULL, '2025-12-26 00:30:33');
INSERT INTO `inventory_log` VALUES (4, 1, 'PURCHASE', 100, 269, 369, 5, 'PURCHASE_RECORD', '李玉华', NULL, NULL, '2025-12-26 01:46:36');
INSERT INTO `inventory_log` VALUES (5, 2, 'SALE', -20, 20, 0, 6, 'SALE_RECORD', '陆雨涵', NULL, NULL, '2025-12-26 01:50:30');
INSERT INTO `inventory_log` VALUES (6, 2, 'PURCHASE', 100, 0, 100, 6, 'PURCHASE_RECORD', '李玉华', NULL, NULL, '2025-12-26 03:00:01');
INSERT INTO `inventory_log` VALUES (7, 2, 'PURCHASE', 100, 100, 200, 7, 'PURCHASE_RECORD', '李玉华', NULL, NULL, '2025-12-26 03:00:04');

-- ----------------------------
-- Table structure for purchase_record
-- ----------------------------
DROP TABLE IF EXISTS `purchase_record`;
CREATE TABLE `purchase_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `purchase_quantity` int NOT NULL COMMENT '采购数量',
  `unit_price` decimal(10, 2) NOT NULL COMMENT '采购单价',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '总金额',
  `purchase_date` date NOT NULL,
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作员',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `supplier_id` bigint NULL DEFAULT NULL COMMENT '供应商ID',
  `supplier_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_purchase_date`(`purchase_date` ASC) USING BTREE,
  INDEX `fk_purchase_supplier`(`supplier_id` ASC) USING BTREE,
  CONSTRAINT `fk_purchase_product` FOREIGN KEY (`product_id`) REFERENCES `water_product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_purchase_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `supplier` (`id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of purchase_record
-- ----------------------------
INSERT INTO `purchase_record` VALUES (1, 1, 100, 0.27, 27.00, '2025-12-24', '李四', '', '2025-12-24 12:21:09', 2, NULL);
INSERT INTO `purchase_record` VALUES (2, 2, 29, 0.80, 23.20, '2025-12-24', '李四', '', '2025-12-24 12:21:37', 3, NULL);
INSERT INTO `purchase_record` VALUES (3, 3, 31, 1.00, 31.00, '2025-12-24', '李四', '', '2025-12-24 14:01:29', 4, NULL);
INSERT INTO `purchase_record` VALUES (4, 1, 50, 0.25, 12.50, '2025-12-26', '张三', NULL, '2025-12-26 00:30:18', 2, NULL);
INSERT INTO `purchase_record` VALUES (5, 1, 100, 0.27, 27.00, '2025-12-26', '李玉华', '', '2025-12-26 01:46:36', NULL, NULL);
INSERT INTO `purchase_record` VALUES (6, 2, 100, 0.80, 80.00, '2025-12-26', '李玉华', '', '2025-12-26 03:00:01', NULL, '农夫山泉食品有限公司');
INSERT INTO `purchase_record` VALUES (7, 2, 100, 0.80, 80.00, '2025-12-26', '李玉华', '', '2025-12-26 03:00:05', NULL, '农夫山泉食品有限公司');

-- ----------------------------
-- Table structure for return_record
-- ----------------------------
DROP TABLE IF EXISTS `return_record`;
CREATE TABLE `return_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `return_quantity` int NOT NULL COMMENT '退货数量',
  `reason` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '退货原因',
  `return_date` date NOT NULL,
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作员',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `return_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `unit_price` decimal(10, 2) NOT NULL,
  `sale_id` bigint NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'UNARCHIVED' COMMENT '归档状态：UNARCHIVED-未归档，ARCHIVED-已归档',
  `total_amount` decimal(10, 2) NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `UK_h6bn6xnftnirjd0uy81x4wybg`(`return_no` ASC) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_return_record_status`(`status` ASC) USING BTREE,
  INDEX `FK_return_sale`(`sale_id` ASC) USING BTREE,
  INDEX `idx_return_date`(`return_date` ASC) USING BTREE,
  CONSTRAINT `FK65fu1r88634v6ernwneqgqbd3` FOREIGN KEY (`sale_id`) REFERENCES `sale_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_return_product` FOREIGN KEY (`product_id`) REFERENCES `water_product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `FK_return_sale` FOREIGN KEY (`sale_id`) REFERENCES `sale_record` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of return_record
-- ----------------------------
INSERT INTO `return_record` VALUES (4, 3, 14, '过期', '2025-12-27', '李四', '2025-12-24 14:02:25', '', 'RET20251224140225184', 3.00, NULL, 'UNARCHIVED', 0.00);
INSERT INTO `return_record` VALUES (12, 1, 5, '', '2025-12-25', '张三', '2025-12-25 20:15:34', '', 'RET1766664934139', 1.00, 1, 'UNARCHIVED', 5.00);
INSERT INTO `return_record` VALUES (13, 3, 5, '客户不满意', '2025-12-26', '王五', '2025-12-26 00:30:33', NULL, 'RET1766680233', 3.00, NULL, 'UNARCHIVED', 15.00);

-- ----------------------------
-- Table structure for sale_record
-- ----------------------------
DROP TABLE IF EXISTS `sale_record`;
CREATE TABLE `sale_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_id` bigint NOT NULL,
  `sale_quantity` int NOT NULL COMMENT '销售数量',
  `unit_price` decimal(10, 2) NOT NULL COMMENT '销售单价',
  `total_amount` decimal(10, 2) NOT NULL COMMENT '总金额',
  `sale_date` date NOT NULL,
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作员',
  `remark` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `complete_time` datetime(6) NULL DEFAULT NULL,
  `delivery_address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `delivery_date` date NULL DEFAULT NULL,
  `delivery_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `delivery_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `order_status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `sale_no` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `customer_id` bigint NULL DEFAULT NULL,
  `customer_name_backup` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `FK2571q3er6y2q8bo0h56hpd6cy`(`customer_id` ASC) USING BTREE,
  INDEX `product_id`(`product_id` ASC) USING BTREE,
  INDEX `idx_sale_date`(`sale_date` ASC) USING BTREE,
  INDEX `idx_sale_customer`(`customer_id` ASC) USING BTREE,
  CONSTRAINT `FK2571q3er6y2q8bo0h56hpd6cy` FOREIGN KEY (`customer_id`) REFERENCES `customer` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_sale_product` FOREIGN KEY (`product_id`) REFERENCES `water_product` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of sale_record
-- ----------------------------
INSERT INTO `sale_record` VALUES (1, 1, 20, 1.00, 20.00, '2025-12-24', NULL, '', '2025-12-24 12:22:28', '2025-12-24 12:23:26.142899', '西华大学', '2025-12-24', '庞璐璐', '18141371866', 'COMPLETED', 'XS1766550148454', NULL, NULL);
INSERT INTO `sale_record` VALUES (2, 3, 1, 1.00, 1.00, '2025-12-24', NULL, '', '2025-12-24 14:20:20', '2025-12-25 16:42:30.662603', '西华', '2025-12-25', '庞璐璐', '18141371866', 'COMPLETED', 'XS1766557219831', NULL, NULL);
INSERT INTO `sale_record` VALUES (3, 1, 40, 1.00, 40.00, '2025-12-25', NULL, '', '2025-12-25 16:43:21', '2025-12-25 16:43:39.528765', '西华', '2025-12-25', '庞璐璐', '18141371866', 'COMPLETED', 'XS1766652201367', 1, NULL);
INSERT INTO `sale_record` VALUES (4, 1, 34, 1.00, 34.00, '2025-12-25', NULL, '', '2025-12-25 19:51:13', '2025-12-25 19:51:38.772527', '西华', '2025-12-25', '庞璐璐', '18141371866', 'COMPLETED', 'XS1766663472836', 1, NULL);
INSERT INTO `sale_record` VALUES (5, 2, 10, 2.00, 20.00, '2025-12-26', '李四', NULL, '2025-12-26 00:30:26', NULL, '测试地址', NULL, NULL, NULL, 'COMPLETED', 'XS1766680226', 1, NULL);
INSERT INTO `sale_record` VALUES (6, 2, 20, 1.00, 20.00, '2025-12-26', NULL, '很重要这个', '2025-12-26 01:50:31', '2025-12-26 01:50:54.829093', '山东省', '2025-12-26', '庞璐璐', '18141371866', 'COMPLETED', 'XS1766685030604', NULL, NULL);

-- ----------------------------
-- Table structure for supplier
-- ----------------------------
DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `supplier_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '供应商编码',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '供应商名称',
  `contact_person` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系人',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '联系电话',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `address` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '地址',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `is_active` tinyint(1) NULL DEFAULT 1 COMMENT '是否合作中',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `supplier_code`(`supplier_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of supplier
-- ----------------------------
INSERT INTO `supplier` VALUES (1, 'SUP004', '康师傅', '未知', '未知', NULL, '未知', NULL, 1, '2025-12-26 00:01:36', '2025-12-26 00:01:36');
INSERT INTO `supplier` VALUES (2, 'SUP001', '娃哈哈', '张经理', '13800138001', NULL, '浙江省杭州市', NULL, 1, '2025-12-26 00:12:03', '2025-12-26 00:12:03');
INSERT INTO `supplier` VALUES (3, 'SUP002', '农夫山泉', '李主任', '13900139002', NULL, '浙江省千岛湖', NULL, 1, '2025-12-26 00:12:03', '2025-12-26 00:12:03');
INSERT INTO `supplier` VALUES (4, 'SUP003', '昆仑山', '王总监', '13700137003', NULL, '青海省格尔木市', NULL, 1, '2025-12-26 00:12:03', '2025-12-26 00:12:03');
INSERT INTO `supplier` VALUES (8, 'SUP006', '王者荣耀', '李华', '120', '12345@qq.com', '背景', '无', 1, '2025-12-26 02:37:51', '2025-12-26 02:37:51');

-- ----------------------------
-- Table structure for water_product
-- ----------------------------
DROP TABLE IF EXISTS `water_product`;
CREATE TABLE `water_product`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `product_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品编号',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `brand` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '品牌',
  `specification` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '规格(如：18.9L/桶)',
  `purchase_price` decimal(10, 2) NOT NULL COMMENT '采购单价',
  `selling_price` decimal(10, 2) NOT NULL COMMENT '销售单价',
  `stock_quantity` int NULL DEFAULT 0 COMMENT '当前库存',
  `min_stock` int NULL DEFAULT 10 COMMENT '最低库存预警',
  `create_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `product_code`(`product_code` ASC) USING BTREE,
  INDEX `idx_product_code`(`product_code` ASC) USING BTREE,
  CONSTRAINT `chk_non_negative_stock` CHECK (`stock_quantity` >= 0),
  CONSTRAINT `chk_positive_price` CHECK ((`purchase_price` > 0) and (`selling_price` > 0)),
  CONSTRAINT `chk_selling_gte_purchase` CHECK (`selling_price` >= `purchase_price`)
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of water_product
-- ----------------------------
INSERT INTO `water_product` VALUES (1, 'WP100', '娃哈哈纯净水550ml', '娃哈哈', '550ml/瓶', 0.27, 1.00, 369, 10, '2025-12-24 12:19:39', '2025-12-26 01:46:36');
INSERT INTO `water_product` VALUES (2, 'WP101', '农夫山泉纯净水550ml', '农夫山泉', '550ml/瓶', 0.80, 2.00, 200, 10, '2025-12-24 12:20:31', '2025-12-26 03:00:05');
INSERT INTO `water_product` VALUES (3, 'WP02', '昆仑山雪山矿泉水', '昆仑山', '500ml/瓶', 1.00, 3.00, 96, 10, '2025-12-24 14:00:29', '2025-12-26 00:30:33');

-- ----------------------------
-- Triggers structure for table purchase_record
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_after_purchase_insert`;
delimiter ;;
CREATE TRIGGER `tr_after_purchase_insert` AFTER INSERT ON `purchase_record` FOR EACH ROW BEGIN
    DECLARE v_previous_quantity INT;
    
    -- 获取当前库存
    SELECT stock_quantity INTO v_previous_quantity 
    FROM water_product WHERE id = NEW.product_id;
    
    -- 更新产品库存
    UPDATE water_product 
    SET stock_quantity = v_previous_quantity + NEW.purchase_quantity,
        update_time = NOW()
    WHERE id = NEW.product_id;
    
    -- 记录库存操作日志
    INSERT INTO inventory_log (
        product_id, log_type, quantity_change, 
        previous_quantity, current_quantity,
        reference_id, reference_type, operator, create_time
    ) VALUES (
        NEW.product_id, 'PURCHASE', NEW.purchase_quantity,
        v_previous_quantity, v_previous_quantity + NEW.purchase_quantity,
        NEW.id, 'PURCHASE_RECORD', NEW.operator, NOW()
    );
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table return_record
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_after_return_insert`;
delimiter ;;
CREATE TRIGGER `tr_after_return_insert` AFTER INSERT ON `return_record` FOR EACH ROW BEGIN
    DECLARE v_previous_quantity INT;
    
    -- 获取当前库存
    SELECT stock_quantity INTO v_previous_quantity 
    FROM water_product WHERE id = NEW.product_id;
    
    -- 更新产品库存
    UPDATE water_product 
    SET stock_quantity = v_previous_quantity + NEW.return_quantity,
        update_time = NOW()
    WHERE id = NEW.product_id;
    
    -- 记录库存操作日志
    INSERT INTO inventory_log (
        product_id, log_type, quantity_change, 
        previous_quantity, current_quantity,
        reference_id, reference_type, operator, create_time
    ) VALUES (
        NEW.product_id, 'RETURN', NEW.return_quantity,
        v_previous_quantity, v_previous_quantity + NEW.return_quantity,
        NEW.id, 'RETURN_RECORD', NEW.operator, NOW()
    );
END
;;
delimiter ;

-- ----------------------------
-- Triggers structure for table sale_record
-- ----------------------------
DROP TRIGGER IF EXISTS `tr_after_sale_insert`;
delimiter ;;
CREATE TRIGGER `tr_after_sale_insert` AFTER INSERT ON `sale_record` FOR EACH ROW BEGIN
    DECLARE v_previous_quantity INT;
    
    -- 获取当前库存
    SELECT stock_quantity INTO v_previous_quantity 
    FROM water_product WHERE id = NEW.product_id;
    
    -- 更新产品库存
    UPDATE water_product 
    SET stock_quantity = v_previous_quantity - NEW.sale_quantity,
        update_time = NOW()
    WHERE id = NEW.product_id;
    
    -- 记录库存操作日志
    INSERT INTO inventory_log (
        product_id, log_type, quantity_change, 
        previous_quantity, current_quantity,
        reference_id, reference_type, operator, create_time
    ) VALUES (
        NEW.product_id, 'SALE', -NEW.sale_quantity,
        v_previous_quantity, v_previous_quantity - NEW.sale_quantity,
        NEW.id, 'SALE_RECORD', NEW.operator, NOW()
    );
END
;;
delimiter ;

SET FOREIGN_KEY_CHECKS = 1;
