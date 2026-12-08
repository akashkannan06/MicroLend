package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.microfinance.lending.enums.LoanStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface LoanService {

    LoanResponse createLoan(CreateLoanRequest request, String username);

    LoanResponse getLoan(UUID loanId);

    Page<LoanResponse> searchLoans(UUID branchId, UUID borrowerId, LoanStatus status, Pageable pageable);

    List<EmiScheduleResponse> getEmiSchedule(UUID loanId);

    RepaymentResponse recordRepayment(UUID loanId, RepaymentRequest request, String username);

    Page<RepaymentResponse> getRepaymentHistory(UUID loanId, Pageable pageable);

    OutstandingResponse getOutstanding(UUID loanId);

    void applyInsuranceSettlement(UUID loanId, BigDecimal settlementAmount);

    void prepay(UUID loanId, PrepaymentRequest request, String username);

    void foreclose(UUID loanId, ForeclosureRequest request, String username);

    void requestInterestWaiver(UUID loanId, InterestWaiverRequest request, String username);

    void approveInterestWaiver(UUID loanId, String username);

    byte[] exportRepaymentHistoryPdf(UUID loanId);

    byte[] exportRepaymentHistoryExcel(UUID loanId);

    BulkRepaymentResult uploadBulkRepayments(byte[] csvBytes, String username);
}
