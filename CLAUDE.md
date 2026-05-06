# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

纯净水进销存管理系统 —— 基于 Spring Boot 2.7 + Thymeleaf 的 Web 应用，管理纯净水的采购、销售、库存、退货、客户和供应商等核心业务。

## 技术栈

- **后端**: Spring Boot 2.7.14, Spring Data JPA, Java 11
- **前端**: Thymeleaf 模板引擎, Bootstrap 5.1 (CDN), Chart.js (CDN)
- **数据库**: MySQL 8.0 (数据库名: `water_management_db`)
- **构建工具**: Maven (通过 `mvnw` 包装器，无需本地安装 Maven)
- **其他**: Lombok (声明在 pom.xml，但实际代码**未使用**，所有实体手工编写 getter/setter)

## 构建与运行

```bash
# 构建项目（跳过测试）
./mvnw clean package -DskipTests

# 直接运行（需本地 MySQL 运行并已创建 water_management_db 数据库）
./mvnw spring-boot:run

# 运行测试
./mvnw test

# 运行单个测试
./mvnw test -Dtest=WaterManagementSystemApplicationTests

# 仅编译检查（不运行测试）
./mvnw compile

# 启动后访问
# http://localhost:8080
```

**数据库要求**: 
- 需提前在 MySQL 中创建 `water_management_db` 数据库（`CREATE DATABASE IF NOT EXISTS water_management_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`）
- 连接配置在 `application.properties`（用户 root，密码需修改为你实际的 MySQL 密码）
- JPA 的 `ddl-auto=update` 会自动建表

**⚠️ 已知启动问题**:
- **`mvnw` 包装器不可用**: 项目缺少 `.mvn/wrapper/` 目录，无法使用 `./mvnw` 命令。请使用系统中安装的 Maven（`mvn` 命令）代替
- **数据库密码**: `application.properties` 中默认密码是 `12345`，需改为你的实际 MySQL root 密码
- **端口被占用**: 如果 8080 端口已被占用，使用 `netstat -ano | grep 8080` 找到进程 PID，然后用 `taskkill //F //PID <PID>` 杀掉

## 项目架构

### 分层结构（标准 MVC）

```
controller/       → @Controller / @RestController，返回 Thymeleaf 视图
enums/            → 枚举定义（目前仅 OrderStatus）
enums/service/    → Service 接口层（注意：不在 service/ 包下，而在 enums/ 下）
enums/service/impl/ → Service 实现层
entity/           → JPA 实体类
repository/       → Spring Data JPA Repository
dto/              → 数据传输对象（统计/排行专用）
config/           → Spring 配置类（目前仅 WebConfig）
```

**⚠️ 包名注意**: `enums/service/` 和 `enums/` 是两个独立的平行包。`enums/` 放枚举类型(`OrderStatus`)，`enums/service/` 放业务 Service，两者没有包含关系。

### 核心业务模块

| 模块 | 实体 | 控制器 | Service 接口 |
|---|---|---|---|
| 产品管理 | WaterProduct | WaterProductController | WaterProductService |
| 客户管理 | Customer | CustomerController | CustomerService |
| 供应商管理 | Supplier | SupplierController | SupplierService |
| 采购管理 | PurchaseRecord | PurchaseController | PurchaseService |
| 销售管理 | SaleRecord | SaleController | SaleService |
| 退货管理 | ReturnRecord | ReturnController | ReturnService |
| 库存变动日志 | InventoryLog | InventoryController | （直接操作 Repository） |

### 核心设计特点

1. **订单状态机**: `OrderStatus` 枚举定义 7 种状态，状态转换路径在 `SaleServiceImpl.validateStatusTransition()` 中严格校验，非法转换抛出 `RuntimeException`
2. **库存管理**: 销售时扣减库存，取消/删除/退货时恢复库存；支持"预留库存"计算（排除已取消/已完成/已退货的未完成订单），实际可用库存 = 库存量 - 预留量
3. **客户统计**: Customer 实体内置 `addPurchase()` / `removePurchase()` 业务方法，销售完成时自动更新客户的 `totalPurchaseAmount` / `totalPurchaseTimes` / `points`
4. **客户名称备份**: SaleRecord 同时关联 Customer 实体和独立的 `customerNameBackup` 字段，防止客户被删除后销售记录丢失客户名称
5. **单号生成**: 销售单号格式 `XS` + 时间戳，退货单号格式 `RET` + 时间戳
6. **数据修复**: 存在 `DataFixController` + `DataFixService` 可批量修复客户统计数据（通过 `/api/fix/customer-stats` 触发），`CustomerController` 也有逐个修复和批量修复入口

## 重要注意事项

### 已知的代码问题

- **`DashboardService` 闲置**: 该类已定义但**未被任何 Controller 使用**，`HomeController` 直接调用各 Service 组装仪表盘数据。修改仪表盘时改 HomeController 即可，无需管 DashboardService
- **`PurchaseRecord.supplier` 字段位置异常**: supplier 关联字段声明在类的顶部（第 12 行），在所有其他字段和 `@Id` 之前，与其他实体的风格不一致
- **删除方式不统一**: `ReturnController.delete()` 使用 `@PostMapping` + `@ResponseBody` 返回 JSON，其他 Controller 均使用 `@GetMapping` 跳转重定向
- **`InventoryController` 不走 Service 层**: 直接注入 `InventoryLogRepository` 进行操作，没有经过 Service 封装

### 无分页

所有列表查询均使用 `findAll()` 全量加载，无 `Pageable` 分页。数据量大时需要考虑添加分页。

### 无安全认证

没有引入 Spring Security，系统完全开放无登录认证。所有页面和 API 均可直接访问。

### 前端说明

- **无静态资源目录**: `src/main/resources/static/` 不存在，Bootstrap/Icons/Chart.js 全部通过 CDN 加载
- **Thymeleaf 模板缓存**: 开发时已关闭 (`spring.thymeleaf.cache=false`)，可直接修改模板无需重启
- **dashboard 使用 Chart.js**: 仪表盘页面通过 CDN 加载 Chart.js 渲染图表

### 错误处理模式

- 各 Controller 自行 try-catch，**没有全局 `@ControllerAdvice` 异常处理器**
- 大部分 Controller 在 catch 中 `return "redirect:...?error=" + encode(message)` 的方式向页面传递错误

### API 端点

- `ApiController`: `/api/products/all`（JSON 产品列表）, `/api/products/low-stock`（JSON 低库存列表）
- `SaleController`: `/sales/api/products`, `/sales/api/customers`, `/sales/api/validate-stock`, `/sales/api/validate-price`
- `DataFixController`: `/api/fix/customer-stats`（触发客户统计数据修复）

### 测试

仅有一个 `WaterManagementSystemApplicationTests` 空测试（contextLoads），测试覆盖严重不足。
