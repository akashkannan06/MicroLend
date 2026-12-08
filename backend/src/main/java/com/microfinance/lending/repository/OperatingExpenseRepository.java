package com.microfinance.lending.repository;

import com.microfinance.lending.entity.OperatingExpense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface OperatingExpenseRepository extends JpaRepository<OperatingExpense, UUID> {
    List<OperatingExpense> findByBranch_IdOrderByExpenseDateDesc(UUID branchId);

    @Query("SELECT SUM(o.amount) FROM OperatingExpense o WHERE o.branch.id = :branchId AND o.expenseDate >= :startDate AND o.expenseDate <= :endDate")
    BigDecimal sumExpensesByBranchAndDateRange(@Param("branchId") UUID branchId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("SELECT SUM(o.amount) FROM OperatingExpense o WHERE o.expenseDate >= :startDate AND o.expenseDate <= :endDate")
    BigDecimal sumTotalExpensesByDateRange(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}
