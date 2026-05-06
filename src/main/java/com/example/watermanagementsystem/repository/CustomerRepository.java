package com.example.watermanagementsystem.repository;

import com.example.watermanagementsystem.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Customer findByCustomerCode(String customerCode);

    Customer findByPhone(String phone);

    List<Customer> findByNameContaining(String name);
    @Query("SELECT c FROM Customer c ORDER BY c.totalPurchaseAmount DESC")
    List<Customer> findTopCustomersByAmount(@Param("limit") int limit);
    @Query("SELECT c FROM Customer c WHERE " +
            "(:customerCode IS NULL OR c.customerCode LIKE %:customerCode%) AND " +
            "(:name IS NULL OR c.name LIKE %:name%) AND " +
            "(:phone IS NULL OR c.phone LIKE %:phone%)")
    List<Customer> searchCustomers(@Param("customerCode") String customerCode,
                                   @Param("name") String name,
                                   @Param("phone") String phone);



    @Query("SELECT c FROM Customer c WHERE c.totalPurchaseTimes >= :minTimes")
    List<Customer> findRegularCustomers(@Param("minTimes") int minTimes);
}