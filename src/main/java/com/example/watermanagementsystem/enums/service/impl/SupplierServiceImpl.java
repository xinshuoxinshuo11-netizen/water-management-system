package com.example.watermanagementsystem.enums.service.impl;

import com.example.watermanagementsystem.entity.Supplier;
import com.example.watermanagementsystem.repository.SupplierRepository;
import com.example.watermanagementsystem.enums.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SupplierServiceImpl implements SupplierService{
    @Autowired
    private SupplierRepository supplierRepository;

    @Override
    public List<Supplier> getAllSuppliers() {
        return supplierRepository.findAll();
    }

    @Override
    public Optional<Supplier> getSupplierById(Long id) {
        return supplierRepository.findById(id);
    }

    @Override
    public Optional<Supplier> getSupplierByCode(String code) {
        return supplierRepository.findBySupplierCode(code);
    }

    @Override
    public Supplier saveSupplier(Supplier supplier) {
        if (supplier.getId() == null) {
            supplier.setCreateTime(LocalDateTime.now());
        }
        supplier.setUpdateTime(LocalDateTime.now());
        return supplierRepository.save(supplier);
    }

    @Override
    public void deleteSupplier(Long id) {
        supplierRepository.deleteById(id);
    }

    @Override
    public List<Supplier> searchSuppliers(String code, String name, String contactPerson,
                                          String phone, Boolean isActive) {
        return supplierRepository.searchSuppliers(code, name, contactPerson, phone, isActive);
    }

    @Override
    public boolean existsByCode(String code) {
        return supplierRepository.existsBySupplierCode(code);
    }

    @Override
    public boolean existsByName(String name) {
        return supplierRepository.existsByName(name);
    }
}
