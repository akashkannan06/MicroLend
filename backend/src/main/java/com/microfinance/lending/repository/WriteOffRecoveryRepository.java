package com.microfinance.lending.repository;

import com.microfinance.lending.entity.WriteOffRecovery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WriteOffRecoveryRepository extends JpaRepository<WriteOffRecovery, UUID> {
    List<WriteOffRecovery> findByLoan_LoanIdOrderByRecoveryDateDesc(UUID loanId);
}
