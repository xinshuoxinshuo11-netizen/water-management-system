package com.example.watermanagementsystem.enums.service.impl;

import com.example.watermanagementsystem.entity.WaterProduct;
import com.example.watermanagementsystem.repository.WaterProductRepository;
import com.example.watermanagementsystem.enums.service.WaterProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class WaterProductServiceImpl implements WaterProductService {

    // 新增日志记录
    private static final Logger log = LoggerFactory.getLogger(WaterProductServiceImpl.class);

    @Autowired
    private WaterProductRepository productRepository;

    @Override
    public WaterProduct addProduct(WaterProduct product) {
        product.setCreateTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public WaterProduct updateProduct(Long id, WaterProduct product) {
        WaterProduct existingProduct = getProductById(id);
        if (existingProduct == null) {
            throw new RuntimeException("产品不存在，ID: " + id);
        }

        // 更新字段
        existingProduct.setProductCode(product.getProductCode());
        existingProduct.setProductName(product.getProductName());
        existingProduct.setBrand(product.getBrand());
        existingProduct.setSpecification(product.getSpecification());
        existingProduct.setPurchasePrice(product.getPurchasePrice());
        existingProduct.setSellingPrice(product.getSellingPrice());
        existingProduct.setStockQuantity(product.getStockQuantity());
        existingProduct.setMinStock(product.getMinStock());
        existingProduct.setUpdateTime(product.getUpdateTime() != null ?
                product.getUpdateTime() : LocalDateTime.now());

        return productRepository.save(existingProduct);
    }

    @Override
    @Transactional
    public boolean deleteProduct(Long id) {
        if (productRepository.existsById(id)) {
            productRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public WaterProduct getProductById(Long id) {
        // 核心修改：异常信息补充产品ID，更具体
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在，ID: " + id));
    }

    @Override
    public WaterProduct getProductByCode(String productCode) {
        return productRepository.findByProductCode(productCode);
    }

    @Override
    public List<WaterProduct> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<WaterProduct> searchProducts(String productCode, String productName, String brand) {
        return productRepository.searchProducts(productCode, productName, brand);
    }

    @Override
    public List<WaterProduct> getLowStockProducts() {
        return productRepository.findLowStockProducts();
    }

    @Override
    @Transactional
    public void updateStock(Long productId, int quantityChange) {
        try {
            WaterProduct product = getProductById(productId);

            int newStock = product.getStockQuantity() + quantityChange;

            if (newStock < 0) {
                throw new RuntimeException(String.format(
                        "库存不足！产品: %s，当前库存: %d，尝试减少: %d",
                        product.getProductName(), product.getStockQuantity(), -quantityChange
                ));
            }

            product.setStockQuantity(newStock);
            product.setUpdateTime(LocalDateTime.now());

            productRepository.save(product);

            log.info("更新产品库存 - 产品: {}，变化: {}，新库存: {}",
                    product.getProductName(), quantityChange, newStock);

        } catch (Exception e) {
            log.error("更新产品库存失败", e);
            throw new RuntimeException("更新产品库存失败: " + e.getMessage());
        }
    }
}