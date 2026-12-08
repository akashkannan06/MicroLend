package com.microfinance.lending.repository;

import com.microfinance.lending.entity.NachMandate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NachMandateRepository extends JpaRepository<NachMandate, UUID> {
    List<NachMandate> findByLoan_LoanId(UUID loanId);
}
