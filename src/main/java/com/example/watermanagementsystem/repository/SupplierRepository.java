package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long>{
    // 按供应商编码查询
    Optional<Supplier> findBySupplierCode(String supplierCode);

    // 按供应商名称查询
    Optional<Supplier> findByName(String name);

    // 按供应商名称模糊查询
    List<Supplier> findByNameContaining(String name);

    // 按联系人查询
    List<Supplier> findByContactPersonContaining(String contactPerson);

    // 查询活跃的供应商
    List<Supplier> findByIsActiveTrue();

    // 综合查询
    @Query("SELECT s FROM Supplier s WHERE " +
            "(:supplierCode IS NULL OR s.supplierCode LIKE %:supplierCode%) AND " +
            "(:name IS NULL OR s.name LIKE %:name%) AND " +
            "(:contactPerson IS NULL OR s.contactPerson LIKE %:contactPerson%) AND " +
            "(:phone IS NULL OR s.phone LIKE %:phone%) AND " +
            "(:isActive IS NULL OR s.isActive = :isActive)")
    List<Supplier> searchSuppliers(@Param("supplierCode") String supplierCode,
                                   @Param("name") String name,
                                   @Param("contactPerson") String contactPerson,
                                   @Param("phone") String phone,
                                   @Param("isActive") Boolean isActive);

    // 检查编码是否存在
    boolean existsBySupplierCode(String supplierCode);

    // 按名称是否存在
    boolean existsByName(String name);
}
