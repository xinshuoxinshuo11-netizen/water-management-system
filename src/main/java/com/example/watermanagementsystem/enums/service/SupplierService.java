package com.example.watermanagementsystem.enums.service;

import com.example.watermanagementsystem.entity.Supplier;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Optional;


public interface SupplierService {
    List<Supplier> getAllSuppliers();
    Optional<Supplier> getSupplierById(Long id);
    Optional<Supplier> getSupplierByCode(String code);
    Supplier saveSupplier(Supplier supplier);
    void deleteSupplier(Long id);
    List<Supplier> searchSuppliers(String code, String name, String contactPerson,
                                   String phone, Boolean isActive);
    boolean existsByCode(String code);
    boolean existsByName(String name);
}
