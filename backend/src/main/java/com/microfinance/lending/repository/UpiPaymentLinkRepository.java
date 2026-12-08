package com.microfinance.lending.repository;

import com.microfinance.lending.entity.UpiPaymentLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface UpiPaymentLinkRepository extends JpaRepository<UpiPaymentLink, UUID> {
    List<UpiPaymentLink> findByLoan_LoanId(UUID loanId);
}
