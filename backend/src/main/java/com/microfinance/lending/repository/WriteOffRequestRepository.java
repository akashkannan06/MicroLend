package com.microfinance.lending.repository;

import com.microfinance.lending.entity.WriteOffRequest;
import com.microfinance.lending.enums.WriteOffStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface WriteOffRequestRepository extends JpaRepository<WriteOffRequest, UUID> {
    
    List<WriteOffRequest> findByLoan_LoanId(UUID loanId);
    
    List<WriteOffRequest> findByStatus(WriteOffStatus status);
}
