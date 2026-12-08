package com.microfinance.lending.repository;

import com.microfinance.lending.entity.LoanProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface LoanProductRepository extends JpaRepository<LoanProduct, UUID> {

    @Query("SELECT p FROM LoanProduct p WHERE p.productCode = :productCode AND p.isActive = true")
    Optional<LoanProduct> findActiveByProductCode(@Param("productCode") String productCode);

    @Query("SELECT p FROM LoanProduct p WHERE p.productCode = :productCode ORDER BY p.version DESC LIMIT 1")
    Optional<LoanProduct> findLatestByProductCode(@Param("productCode") String productCode);

    Page<LoanProduct> findByIsActive(Boolean isActive, Pageable pageable);

    @Query("SELECT p FROM LoanProduct p WHERE LOWER(p.productName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<LoanProduct> findByProductNameContainingIgnoreCase(@Param("name") String name, Pageable pageable);
    
    @Query("SELECT p FROM LoanProduct p WHERE LOWER(p.productCode) LIKE LOWER(CONCAT('%', :code, '%'))")
    Page<LoanProduct> findByProductCodeContainingIgnoreCase(@Param("code") String code, Pageable pageable);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = :isActive AND LOWER(p.productName) LIKE LOWER(CONCAT('%', :name, '%'))")
    Page<LoanProduct> findByIsActiveAndProductNameContainingIgnoreCase(@Param("isActive") Boolean isActive, @Param("name") String name, Pageable pageable);

    @Query("SELECT p FROM LoanProduct p WHERE p.isActive = :isActive AND LOWER(p.productCode) LIKE LOWER(CONCAT('%', :code, '%'))")
    Page<LoanProduct> findByIsActiveAndProductCodeContainingIgnoreCase(@Param("isActive") Boolean isActive, @Param("code") String code, Pageable pageable);

}
