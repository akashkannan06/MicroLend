package com.microfinance.lending.repository;

import com.microfinance.lending.entity.FieldVisit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface FieldVisitRepository extends JpaRepository<FieldVisit, UUID> {
    Page<FieldVisit> findByOfficer_IdAndVisitDate(UUID officerId, LocalDate visitDate, Pageable pageable);
}
