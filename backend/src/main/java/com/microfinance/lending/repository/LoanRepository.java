package com.microfinance.lending.repository;

import com.microfinance.lending.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.microfinance.lending.enums.LoanStatus;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {

    Optional<Loan> findByApplication_ApplicationId(UUID applicationId);

    Page<Loan> findByBorrower_Id(UUID borrowerId, Pageable pageable);

    Page<Loan> findByBranch_Id(UUID branchId, Pageable pageable);

    @Query("SELECT l FROM Loan l WHERE " +
           "(:branchId IS NULL OR l.branch.id = :branchId) AND " +
           "(:borrowerId IS NULL OR l.borrower.id = :borrowerId) AND " +
           "(:status IS NULL OR l.loanStatus = :status)")
    Page<Loan> searchLoans(@Param("branchId") UUID branchId, 
                           @Param("borrowerId") UUID borrowerId, 
                           @Param("status") LoanStatus status, 
                           Pageable pageable);

    boolean existsByLoanNumber(String loanNumber);
}
