package com.microfinance.lending.repository;

import com.microfinance.lending.entity.CashReconciliation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CashReconciliationRepository extends JpaRepository<CashReconciliation, UUID> {
    Optional<CashReconciliation> findByOfficer_IdAndReconciliationDate(UUID officerId, LocalDate reconciliationDate);
}
