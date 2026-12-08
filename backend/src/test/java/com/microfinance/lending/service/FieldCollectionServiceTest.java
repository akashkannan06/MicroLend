package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.*;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.FieldCollectionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FieldCollectionServiceTest {

    private CollectionPlanRepository collectionPlanRepository;
    private FieldVisitRepository fieldVisitRepository;
    private CashReconciliationRepository cashReconciliationRepository;
    private LoanService loanService;
    private UserRepository userRepository;
    private BorrowerRepository borrowerRepository;
    private EmiScheduleRepository emiScheduleRepository;
    private AuditService auditService;
    private RepaymentTransactionRepository repaymentTransactionRepository;
    
    private FieldCollectionService fieldCollectionService;

    @BeforeEach
    void setUp() {
        collectionPlanRepository = mock(CollectionPlanRepository.class);
        fieldVisitRepository = mock(FieldVisitRepository.class);
        cashReconciliationRepository = mock(CashReconciliationRepository.class);
        loanService = mock(LoanService.class);
        userRepository = mock(UserRepository.class);
        borrowerRepository = mock(BorrowerRepository.class);
        emiScheduleRepository = mock(EmiScheduleRepository.class);
        auditService = mock(AuditService.class);
        repaymentTransactionRepository = mock(RepaymentTransactionRepository.class);

        fieldCollectionService = new FieldCollectionServiceImpl(
                collectionPlanRepository, fieldVisitRepository, cashReconciliationRepository,
                loanService, userRepository, borrowerRepository, emiScheduleRepository,
                auditService, repaymentTransactionRepository
        );
    }

    @Test
    void recordCollection_success_delegatesToLoanService() {
        UUID planId = UUID.randomUUID();
        String username = "loanofficer1";

        User officer = new User();
        officer.setId(UUID.randomUUID());
        officer.setUsername(username);

        Loan loan = new Loan();
        loan.setLoanId(UUID.randomUUID());

        Borrower borrower = new Borrower();
        borrower.setId(UUID.randomUUID());
        borrower.setFullName("Test Borrower");
        loan.setBorrower(borrower);

        EmiSchedule emi = new EmiSchedule();
        emi.setEmiId(UUID.randomUUID());
        emi.setInstallmentNumber(1);

        CollectionPlan plan = new CollectionPlan();
        plan.setPlanId(planId);
        plan.setOfficer(officer);
        plan.setLoan(loan);
        plan.setEmi(emi);
        plan.setExpectedAmount(new BigDecimal("1000.00"));
        plan.setStatus(CollectionStatus.PENDING);

        CollectionRecordRequest request = new CollectionRecordRequest();
        request.setPaymentAmount(new BigDecimal("1000.00"));
        request.setPaymentMode("CASH");
        request.setTransactionRef("TXN-1234");
        request.setGpsLat(new BigDecimal("12.34"));
        request.setGpsLng(new BigDecimal("56.78"));

        when(userRepository.findByUsername(username)).thenReturn(Optional.of(officer));
        when(collectionPlanRepository.findById(planId)).thenReturn(Optional.of(plan));
        
        // Mock loanService response
        RepaymentResponse repaymentResponse = new RepaymentResponse();
        repaymentResponse.setTransactionId(UUID.randomUUID());
        when(loanService.recordRepayment(any(), any(), any())).thenReturn(repaymentResponse);

        fieldCollectionService.recordCollection(planId, request, username);

        // Verify delegation to LoanService
        verify(loanService, times(1)).recordRepayment(eq(loan.getLoanId()), any(RepaymentRequest.class), eq(username));
        
        // Verify plan status updated
        assertEquals(CollectionStatus.COMPLETED, plan.getStatus());
        verify(collectionPlanRepository, times(1)).save(plan);
    }
}
