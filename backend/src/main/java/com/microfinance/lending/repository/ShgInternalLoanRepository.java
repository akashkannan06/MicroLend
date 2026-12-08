package com.microfinance.lending.repository;

import com.microfinance.lending.entity.ShgInternalLoan;
import com.microfinance.lending.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShgInternalLoanRepository extends JpaRepository<ShgInternalLoan, UUID> {
    List<ShgInternalLoan> findByGroup_GroupId(UUID groupId);
    List<ShgInternalLoan> findByGroup_GroupIdAndStatus(UUID groupId, LoanStatus status);
}
