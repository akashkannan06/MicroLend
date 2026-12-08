package com.microfinance.lending.repository;

import com.microfinance.lending.entity.CollectionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CollectionPlanRepository extends JpaRepository<CollectionPlan, UUID> {
    List<CollectionPlan> findByOfficer_IdAndCollectionDate(UUID officerId, LocalDate collectionDate);
    boolean existsByEmi_EmiId(UUID emiId);
}
