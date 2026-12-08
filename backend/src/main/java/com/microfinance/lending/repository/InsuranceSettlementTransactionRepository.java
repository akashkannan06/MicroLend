package com.microfinance.lending.repository;

import com.microfinance.lending.entity.InsuranceSettlementTransaction;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InsuranceSettlementTransactionRepository extends JpaRepository<InsuranceSettlementTransaction, UUID> {
    List<InsuranceSettlementTransaction> findByLoan_LoanId(UUID loanId);
}
