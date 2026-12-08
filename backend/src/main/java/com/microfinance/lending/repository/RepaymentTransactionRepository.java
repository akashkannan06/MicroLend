package com.microfinance.lending.repository;

import com.microfinance.lending.entity.RepaymentTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RepaymentTransactionRepository extends JpaRepository<RepaymentTransaction, UUID> {

    Page<RepaymentTransaction> findByLoan_LoanId(UUID loanId, Pageable pageable);

    Optional<RepaymentTransaction> findByTransactionRef(String transactionRef);

    boolean existsByTransactionRef(String transactionRef);

    boolean existsByReceiptNumber(String receiptNumber);
}
