package com.microfinance.lending.repository;

import com.microfinance.lending.entity.OfficerIncentive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OfficerIncentiveRepository extends JpaRepository<OfficerIncentive, UUID> {
    Optional<OfficerIncentive> findByOfficer_IdAndTargetMonthAndTargetYear(UUID officerId, Integer targetMonth, Integer targetYear);
    List<OfficerIncentive> findByOfficer_Id(UUID officerId);
}
