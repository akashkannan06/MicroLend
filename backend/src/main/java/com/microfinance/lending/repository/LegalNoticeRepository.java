package com.microfinance.lending.repository;

import com.microfinance.lending.entity.LegalNotice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LegalNoticeRepository extends JpaRepository<LegalNotice, UUID> {
    
    List<LegalNotice> findByLoan_LoanId(UUID loanId);
}
