package com.microfinance.lending.repository;

import com.microfinance.lending.entity.LoanInsurancePolicy;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LoanInsurancePolicyRepository extends JpaRepository<LoanInsurancePolicy, UUID> {
    Optional<LoanInsurancePolicy> findByLoan_LoanId(UUID loanId);
}
