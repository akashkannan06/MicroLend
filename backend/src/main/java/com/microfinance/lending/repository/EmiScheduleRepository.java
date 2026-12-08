package com.microfinance.lending.repository;

import com.microfinance.lending.entity.EmiSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EmiScheduleRepository extends JpaRepository<EmiSchedule, UUID> {

    List<EmiSchedule> findByLoan_LoanIdOrderByInstallmentNumberAsc(UUID loanId);
}
