package com.microfinance.lending.repository;

import com.microfinance.lending.entity.RestructuringRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface RestructuringRequestRepository extends JpaRepository<RestructuringRequest, UUID> {
    List<RestructuringRequest> findByLoan_LoanIdOrderByCreatedAtDesc(UUID loanId);
}
