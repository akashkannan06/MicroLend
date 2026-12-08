package com.microfinance.lending.repository;

import com.microfinance.lending.entity.DisbursementBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DisbursementBatchRepository extends JpaRepository<DisbursementBatch, UUID> {
}
