package com.microfinance.lending.service;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.*;
import com.microfinance.lending.exception.*;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.LoanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LoanServiceTest {

    private LoanRepository loanRepository;
    private LoanApplicationRepository loanApplicationRepository;
    private EmiScheduleRepository emiScheduleRepository;
    private RepaymentTransactionRepository repaymentTransactionRepository;
    private UserRepository userRepository;
    private AuditService auditService;
    private HolidayService holidayService;
    private ApplicationContext applicationContext;
    private InsuranceService insuranceService;
    private ApplicationEventPublisher eventPublisher;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        loanRepository = mock(LoanRepository.class);
        loanApplicationRepository = mock(LoanApplicationRepository.class);
        emiScheduleRepository = mock(EmiScheduleRepository.class);
        repaymentTransactionRepository = mock(RepaymentTransactionRepository.class);
        userRepository = mock(UserRepository.class);
        auditService = mock(AuditService.class);
        holidayService = mock(HolidayService.class);
        applicationContext = mock(ApplicationContext.class);
        insuranceService = mock(InsuranceService.class);
        eventPublisher = mock(ApplicationEventPublisher.class);

        // Default mock behavior for holidayService
        when(holidayService.getNextWorkingDay(any(LocalDate.class))).thenAnswer(i -> i.getArgument(0));

        loanService = new LoanServiceImpl(
                loanRepository, loanApplicationRepository, emiScheduleRepository,
                repaymentTransactionRepository, userRepository, auditService, holidayService, applicationContext, insuranceService, eventPublisher
        );
    }

    // ==================== LOAN CREATION ====================

    @Test
    void createLoan_applicationNotApproved_throwsException() {
        CreateLoanRequest request = new CreateLoanRequest();
        request.setApplicationId(UUID.randomUUID());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        LoanApplication app = new LoanApplication();
        app.setApplicationId(request.getApplicationId());
        app.setStatus(ApplicationStatus.DRAFT);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanApplicationRepository.findById(request.getApplicationId())).thenReturn(Optional.of(app));

        assertThrows(InvalidLoanStateException.class, () -> loanService.createLoan(request, "officer"));
    }

    @Test
    void createLoan_duplicateLoanFromSameApplication_throwsException() {
        UUID appId = UUID.randomUUID();
        CreateLoanRequest request = new CreateLoanRequest();
        request.setApplicationId(appId);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        LoanApplication app = new LoanApplication();
        app.setApplicationId(appId);
        app.setStatus(ApplicationStatus.APPROVED);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanApplicationRepository.findById(appId)).thenReturn(Optional.of(app));
        when(loanRepository.findByApplication_ApplicationId(appId)).thenReturn(Optional.of(new Loan()));

        assertThrows(InvalidLoanStateException.class, () -> loanService.createLoan(request, "officer"));
    }

    @Test
    void createLoan_approvedApplication_createsLoanAndSchedule() {
        UUID appId = UUID.randomUUID();
        CreateLoanRequest request = new CreateLoanRequest();
        request.setApplicationId(appId);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Branch branch = new Branch();
        branch.setId(UUID.randomUUID());

        LoanProduct product = new LoanProduct();
        product.setProductId(UUID.randomUUID());
        product.setProductName("Agri Loan");
        product.setInterestRate(new BigDecimal("12.00"));
        product.setInterestMethod(InterestMethod.FLAT);
        product.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        product.setProcessingFeePct(new BigDecimal("1.00"));
        product.setInsurancePremiumPct(new BigDecimal("0.50"));

        Borrower borrower = new Borrower();
        borrower.setId(UUID.randomUUID());
        borrower.setFullName("Test Borrower");

        LoanApplication app = new LoanApplication();
        app.setApplicationId(appId);
        app.setStatus(ApplicationStatus.APPROVED);
        app.setProduct(product);
        app.setBorrower(borrower);
        app.setBranch(branch);
        app.setAppliedAmount(new BigDecimal("10000.00"));
        app.setTenureMonths(12);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanApplicationRepository.findById(appId)).thenReturn(Optional.of(app));
        when(loanRepository.findByApplication_ApplicationId(appId)).thenReturn(Optional.empty());
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan l = invocation.getArgument(0);
            l.setLoanId(UUID.randomUUID());
            return l;
        });

        LoanResponse response = loanService.createLoan(request, "officer");

        assertNotNull(response);
        assertEquals(LoanStatus.PENDING_DISBURSEMENT, response.getLoanStatus());
        assertEquals(new BigDecimal("10000.00"), response.getPrincipalAmount());
        assertEquals(new BigDecimal("12.00"), response.getInterestRate());
        assertEquals(InterestMethod.FLAT, response.getInterestMethod());
        verify(emiScheduleRepository).saveAll(anyList());
    }

    // ==================== EMI CALCULATION — FLAT ====================

    /**
     * Manual verification:
     * Principal = 10,000, Rate = 12% p.a., Tenure = 12 months, FLAT
     * Total Interest = 10000 × 12 × 12 / (100 × 12) = 1200.00
     * Total Payable = 10000 + 1200 = 11200.00
     * EMI = 11200 / 12 = 933.33
     * Interest per installment = 1200 / 12 = 100.00
     * Principal per installment = 933.33 - 100.00 = 833.33
     */
    @Test
    void createLoan_flatInterest_correctEmiCalculation() {
        UUID appId = UUID.randomUUID();
        CreateLoanRequest request = new CreateLoanRequest();
        request.setApplicationId(appId);

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Branch branch = new Branch();
        branch.setId(UUID.randomUUID());

        LoanProduct product = new LoanProduct();
        product.setProductId(UUID.randomUUID());
        product.setProductName("Flat Product");
        product.setInterestRate(new BigDecimal("12.00"));
        product.setInterestMethod(InterestMethod.FLAT);
        product.setRepaymentFrequency(RepaymentFrequency.MONTHLY);
        product.setProcessingFeePct(BigDecimal.ZERO);
        product.setInsurancePremiumPct(BigDecimal.ZERO);

        Borrower borrower = new Borrower();
        borrower.setId(UUID.randomUUID());
        borrower.setFullName("Test Borrower");

        LoanApplication app = new LoanApplication();
        app.setApplicationId(appId);
        app.setStatus(ApplicationStatus.APPROVED);
        app.setProduct(product);
        app.setBorrower(borrower);
        app.setBranch(branch);
        app.setAppliedAmount(new BigDecimal("10000.00"));
        app.setTenureMonths(12);

        List<EmiSchedule> capturedSchedule = new ArrayList<>();

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanApplicationRepository.findById(appId)).thenReturn(Optional.of(app));
        when(loanRepository.findByApplication_ApplicationId(appId)).thenReturn(Optional.empty());
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> {
            Loan l = invocation.getArgument(0);
            l.setLoanId(UUID.randomUUID());
            return l;
        });
        when(emiScheduleRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<EmiSchedule> schedule = invocation.getArgument(0);
            capturedSchedule.addAll(schedule);
            return schedule;
        });

        loanService.createLoan(request, "officer");

        assertEquals(12, capturedSchedule.size());

        // Verify first installment
        EmiSchedule first = capturedSchedule.get(0);
        assertEquals(new BigDecimal("100.00"), first.getInterestDue());
        assertEquals(new BigDecimal("833.33"), first.getPrincipalDue());
        assertEquals(new BigDecimal("933.33"), first.getTotalDue());

        // Verify total sums match exactly
        BigDecimal totalPrincipal = capturedSchedule.stream().map(EmiSchedule::getPrincipalDue).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalInterest = capturedSchedule.stream().map(EmiSchedule::getInterestDue).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("10000.00").compareTo(totalPrincipal));
        assertEquals(0, new BigDecimal("1200.00").compareTo(totalInterest));
    }

    // ==================== REPAYMENT ====================

    @Test
    void recordRepayment_duplicateRef_throwsException() {
        UUID loanId = UUID.randomUUID();
        RepaymentRequest request = new RepaymentRequest();
        request.setPaymentAmount(new BigDecimal("1000.00"));
        request.setPaymentDate(LocalDate.now());
        request.setTransactionRef("TXN-DUPLICATE");
        request.setReceiptNumber("REC-DUP");
        request.setCollectionDate(LocalDate.now());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.ACTIVE);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(repaymentTransactionRepository.existsByTransactionRef("TXN-DUPLICATE")).thenReturn(true);

        assertThrows(DuplicateTransactionException.class, () -> loanService.recordRepayment(loanId, request, "officer"));
    }

    @Test
    void recordRepayment_closedLoan_throwsException() {
        UUID loanId = UUID.randomUUID();
        RepaymentRequest request = new RepaymentRequest();
        request.setPaymentAmount(new BigDecimal("1000.00"));
        request.setPaymentDate(LocalDate.now());
        request.setTransactionRef("TXN-001");
        request.setReceiptNumber("REC-001");
        request.setCollectionDate(LocalDate.now());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.CLOSED);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

        assertThrows(InvalidLoanStateException.class, () -> loanService.recordRepayment(loanId, request, "officer"));
    }

    // ==================== INTEREST-FIRST ALLOCATION ====================

    @Test
    void recordRepayment_interestFirstAllocation_correct() {
        UUID loanId = UUID.randomUUID();
        RepaymentRequest request = new RepaymentRequest();
        request.setPaymentAmount(new BigDecimal("800.00"));
        request.setPaymentDate(LocalDate.now());
        request.setTransactionRef("TXN-ALLOC-001");
        request.setReceiptNumber("REC-ALLOC-001");
        request.setCollectionDate(LocalDate.now());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.ACTIVE);
        loan.setOutstandingPrincipal(new BigDecimal("10000.00"));

        EmiSchedule emi = new EmiSchedule();
        emi.setEmiId(UUID.randomUUID());
        emi.setLoan(loan);
        emi.setInstallmentNumber(1);
        emi.setInterestDue(new BigDecimal("500.00"));
        emi.setPrincipalDue(new BigDecimal("833.00"));
        emi.setTotalDue(new BigDecimal("1333.00"));
        emi.setInterestPaid(BigDecimal.ZERO);
        emi.setPrincipalPaid(BigDecimal.ZERO);
        emi.setTotalPaid(BigDecimal.ZERO);
        emi.setPaymentStatus(PaymentStatus.PENDING);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(repaymentTransactionRepository.existsByTransactionRef("TXN-ALLOC-001")).thenReturn(false);
        when(emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId)).thenReturn(List.of(emi));
        when(repaymentTransactionRepository.save(any(RepaymentTransaction.class))).thenAnswer(inv -> {
            RepaymentTransaction t = inv.getArgument(0);
            t.setTransactionId(UUID.randomUUID());
            return t;
        });

        RepaymentResponse response = loanService.recordRepayment(loanId, request, "officer");

        // Payment of 800: interest due = 500 (fully paid), principal due = 833 → 300 paid
        assertEquals(new BigDecimal("500.00"), response.getInterestComponent());
        assertEquals(new BigDecimal("300.00"), response.getPrincipalComponent());
        assertEquals(TransactionStatus.SUCCESS, response.getStatus());
    }

    // ==================== PREPAYMENT ====================

    @Test
    void prepay_exceedsOutstanding_throwsException() {
        UUID loanId = UUID.randomUUID();
        PrepaymentRequest request = new PrepaymentRequest();
        request.setAmount(new BigDecimal("50000.00"));
        request.setTransactionRef("TXN-PRE-001");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.ACTIVE);
        loan.setOutstandingPrincipal(new BigDecimal("10000.00"));

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(repaymentTransactionRepository.existsByTransactionRef("TXN-PRE-001")).thenReturn(false);

        assertThrows(InvalidLoanStateException.class, () -> loanService.prepay(loanId, request, "officer"));
    }

    // ==================== FORECLOSURE ====================

    @Test
    void foreclose_inactiveLoan_throwsException() {
        UUID loanId = UUID.randomUUID();
        ForeclosureRequest request = new ForeclosureRequest();
        request.setTransactionRef("TXN-FC-001");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("manager");

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.CLOSED);

        when(userRepository.findByUsername("manager")).thenReturn(Optional.of(user));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

        assertThrows(InvalidLoanStateException.class, () -> loanService.foreclose(loanId, request, "manager"));
    }

    // ==================== INTEREST WAIVER ====================

    @Test
    void requestInterestWaiver_inactiveLoan_throwsException() {
        UUID loanId = UUID.randomUUID();
        InterestWaiverRequest request = new InterestWaiverRequest();
        request.setWaiverAmount(new BigDecimal("100.00"));
        request.setReason("Goodwill");

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("officer");

        Loan loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanStatus(LoanStatus.CLOSED);

        when(userRepository.findByUsername("officer")).thenReturn(Optional.of(user));
        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));

        assertThrows(InvalidLoanStateException.class, () -> loanService.requestInterestWaiver(loanId, request, "officer"));
    }
}
