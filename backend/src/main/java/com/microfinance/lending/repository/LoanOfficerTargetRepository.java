package com.microfinance.lending.repository;

import com.microfinance.lending.entity.LoanOfficerTarget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanOfficerTargetRepository extends JpaRepository<LoanOfficerTarget, UUID> {
    Optional<LoanOfficerTarget> findByOfficer_IdAndTargetMonthAndTargetYear(UUID officerId, Integer targetMonth, Integer targetYear);
    List<LoanOfficerTarget> findByOfficer_Id(UUID officerId);
}
