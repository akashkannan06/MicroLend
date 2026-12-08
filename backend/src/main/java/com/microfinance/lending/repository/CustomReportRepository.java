package com.microfinance.lending.repository;

import com.microfinance.lending.entity.CustomReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomReportRepository extends JpaRepository<CustomReport, UUID> {
}
