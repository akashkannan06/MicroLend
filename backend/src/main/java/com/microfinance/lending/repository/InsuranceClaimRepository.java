package com.microfinance.lending.repository;

import com.microfinance.lending.entity.InsuranceClaim;
import com.microfinance.lending.enums.ClaimStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, UUID> {
    List<InsuranceClaim> findByLoan_LoanId(UUID loanId);
    List<InsuranceClaim> findByStatus(ClaimStatus status);
}
