package com.microfinance.lending.repository;

import com.microfinance.lending.entity.DisbursementTransaction;
import com.microfinance.lending.enums.DisbursementMode;
import com.microfinance.lending.enums.DisbursementStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DisbursementTransactionRepository extends JpaRepository<DisbursementTransaction, UUID> {
    List<DisbursementTransaction> findByLoan_LoanId(UUID loanId);
    Optional<DisbursementTransaction> findByReferenceNumber(String referenceNumber);
    List<DisbursementTransaction> findByModeAndStatus(DisbursementMode mode, DisbursementStatus status);
}
