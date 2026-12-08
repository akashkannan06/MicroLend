package com.microfinance.lending.repository;

import com.microfinance.lending.entity.EwsScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EwsScoreRepository extends JpaRepository<EwsScore, UUID> {
    Optional<EwsScore> findTopByLoan_LoanIdOrderByCalculatedAtDesc(UUID loanId);
}
