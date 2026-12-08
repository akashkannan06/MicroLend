package com.microfinance.lending.repository;

import com.microfinance.lending.entity.DelinquencyRecord;
import com.microfinance.lending.enums.DpdBucket;
import com.microfinance.lending.enums.NpaClassification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DelinquencyRecordRepository extends JpaRepository<DelinquencyRecord, UUID> {
    
    Optional<DelinquencyRecord> findByLoan_LoanId(UUID loanId);
    
    List<DelinquencyRecord> findByDpdBucket(DpdBucket dpdBucket);
    
    List<DelinquencyRecord> findByNpaClassification(NpaClassification classification);

    @Query("SELECT COUNT(d) FROM DelinquencyRecord d WHERE d.loan.branch.id = :branchId AND d.daysPastDue > :minDpd")
    long countDelinquentLoansByBranch(@Param("branchId") UUID branchId, @Param("minDpd") int minDpd);

    @Query("SELECT SUM(d.outstandingPrincipal) FROM DelinquencyRecord d WHERE d.loan.branch.id = :branchId AND d.daysPastDue > :minDpd")
    BigDecimal sumOutstandingPrincipalByBranchAndDpdGreaterThan(@Param("branchId") UUID branchId, @Param("minDpd") int minDpd);
    @Query("SELECT COUNT(d) FROM DelinquencyRecord d WHERE d.daysPastDue > :minDpd")
    long countDelinquentLoans(@Param("minDpd") int minDpd);

    @Query("SELECT SUM(d.outstandingPrincipal) FROM DelinquencyRecord d WHERE d.daysPastDue > :minDpd")
    BigDecimal sumOutstandingPrincipalByDpdGreaterThan(@Param("minDpd") int minDpd);
}
