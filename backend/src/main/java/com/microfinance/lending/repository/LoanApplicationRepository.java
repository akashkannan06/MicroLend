package com.microfinance.lending.repository;

import com.microfinance.lending.entity.LoanApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.microfinance.lending.enums.ApplicationStatus;

@Repository
public interface LoanApplicationRepository extends JpaRepository<LoanApplication, UUID> {
    
    Page<LoanApplication> findByBorrower_Id(UUID borrowerId, Pageable pageable);
    
    Page<LoanApplication> findByBranch_Id(UUID branchId, Pageable pageable);
    
    @Query("SELECT a FROM LoanApplication a WHERE " +
           "(:branchId IS NULL OR a.branch.id = :branchId) AND " +
           "(:borrowerId IS NULL OR a.borrower.id = :borrowerId) AND " +
           "(:status IS NULL OR a.status = :status)")
    Page<LoanApplication> searchApplications(@Param("branchId") UUID branchId, 
                                             @Param("borrowerId") UUID borrowerId, 
                                             @Param("status") ApplicationStatus status, 
                                             Pageable pageable);
    
    boolean existsByApplicationNumber(String applicationNumber);
}
