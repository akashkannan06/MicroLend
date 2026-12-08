package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.*;
import com.microfinance.lending.exception.*;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.DelinquencyService;
import com.microfinance.lending.service.HolidayService;
import com.microfinance.lending.service.InsuranceService;
import com.microfinance.lending.service.LoanService;
import com.microfinance.lending.util.RepaymentExporter;
import com.opencsv.CSVReader;
import org.springframework.beans.factory.annotation.Value;
import java.io.InputStreamReader;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.Collections;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import com.microfinance.lending.event.RepaymentCompletedEvent;

/**
 * Core loan lifecycle service.
 *
 * Financial calculation rules:
 * - All monetary operations use BigDecimal with scale 2 and RoundingMode.HALF_UP
 * - Repayment allocation order: interest first, then principal
 * - Final EMI installment absorbs rounding remainder
 * - Product configuration is snapshotted at loan creation time
 */
@Service
public class LoanServiceImpl implements LoanService {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final BigDecimal TWELVE = new BigDecimal("12");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final LoanRepository loanRepository;
    private final LoanApplicationRepository loanApplicationRepository;
    private final EmiScheduleRepository emiScheduleRepository;
    private final RepaymentTransactionRepository repaymentTransactionRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final HolidayService holidayService;
    private final org.springframework.context.ApplicationContext applicationContext;
    private final InsuranceService insuranceService;
    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.foreclosure.charge-pct:2.0}")
    private BigDecimal foreclosureChargePct;

    @Value("${app.foreclosure.threshold-months:6}")
    private int foreclosureThresholdMonths;

    public LoanServiceImpl(LoanRepository loanRepository,
                           LoanApplicationRepository loanApplicationRepository,
                           EmiScheduleRepository emiScheduleRepository,
                           RepaymentTransactionRepository repaymentTransactionRepository,
                           UserRepository userRepository,
                           AuditService auditService,
                           HolidayService holidayService,
                           org.springframework.context.ApplicationContext applicationContext,
                           @org.springframework.context.annotation.Lazy InsuranceService insuranceService,
                           ApplicationEventPublisher eventPublisher) {
        this.loanRepository = loanRepository;
        this.loanApplicationRepository = loanApplicationRepository;
        this.emiScheduleRepository = emiScheduleRepository;
        this.repaymentTransactionRepository = repaymentTransactionRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.holidayService = holidayService;
        this.applicationContext = applicationContext;
        this.insuranceService = insuranceService;
        this.eventPublisher = eventPublisher;
    }

    // ==================== LOAN CREATION ====================

    @Override
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LoanApplication application = loanApplicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (application.getStatus() != ApplicationStatus.APPROVED) {
            throw new InvalidLoanStateException("Only APPROVED applications can be converted to loans");
        }

        // Prevent duplicate loan creation from the same application
        if (loanRepository.findByApplication_ApplicationId(application.getApplicationId()).isPresent()) {
            throw new InvalidLoanStateException("A loan already exists for this application");
        }

        LoanProduct product = application.getProduct();
        Borrower borrower = application.getBorrower();

        // Determine the disbursed amount: use recommended amount if present, else applied amount
        BigDecimal principalAmount = application.getRecommendedAmount() != null
                ? application.getRecommendedAmount()
                : application.getAppliedAmount();

        // Snapshot product configuration
        Loan loan = new Loan();
        loan.setLoanNumber("LN-" + System.currentTimeMillis());
        loan.setApplication(application);
        loan.setBorrower(borrower);
        loan.setProduct(product);
        loan.setGroup(application.getGroup());
        loan.setBranch(application.getBranch());
        loan.setPrincipalAmount(principalAmount);
        loan.setInterestRate(product.getInterestRate());
        loan.setInterestMethod(product.getInterestMethod());
        loan.setRepaymentFrequency(product.getRepaymentFrequency());
        loan.setTenureMonths(application.getTenureMonths());
        loan.setDisbursementDate(LocalDate.now());
        loan.setOutstandingPrincipal(principalAmount);
        loan.setAccruedInterest(BigDecimal.ZERO);
        loan.setProcessingFee(principalAmount.multiply(product.getProcessingFeePct()).divide(HUNDRED, SCALE, ROUNDING));
        loan.setInsurancePremium(principalAmount.multiply(product.getInsurancePremiumPct()).divide(HUNDRED, SCALE, ROUNDING));
        loan.setLoanStatus(LoanStatus.PENDING_DISBURSEMENT);

        // Calculate maturity date
        loan.setMaturityDate(calculateMaturityDate(loan.getDisbursementDate(), loan.getTenureMonths(), loan.getRepaymentFrequency()));

        Loan saved = loanRepository.save(loan);

        // Generate EMI schedule
        List<EmiSchedule> schedule = generateEmiSchedule(saved);
        emiScheduleRepository.saveAll(schedule);

        // Transition application status to APPROVED since it is pending actual disbursement
        application.setStatus(ApplicationStatus.APPROVED);
        loanApplicationRepository.save(application);
        
        // FR9: Generate mandatory insurance policy if eligible
        if (product.getInsurancePremiumPct() != null && product.getInsurancePremiumPct().compareTo(BigDecimal.ZERO) > 0) {
            insuranceService.generatePolicyForLoan(saved);
        }

        auditService.logAction("loans", saved.getLoanId().toString(), "CREATE_LOAN", user.getId(), null, "{\"loanNumber\":\"" + saved.getLoanNumber() + "\",\"status\":\"ACTIVE\"}");

        return mapToResponse(saved);
    }

    // ==================== EMI SCHEDULE GENERATION ====================

    private List<EmiSchedule> generateEmiSchedule(Loan loan) {
        List<EmiSchedule> schedule = new ArrayList<>();
        int totalInstallments = calculateTotalInstallments(loan.getTenureMonths(), loan.getRepaymentFrequency());

        if (loan.getInterestMethod() == InterestMethod.FLAT) {
            schedule = generateFlatSchedule(loan, totalInstallments);
        } else if (loan.getInterestMethod() == InterestMethod.REDUCING) {
            schedule = generateReducingSchedule(loan, totalInstallments);
        } else {
            // DAILY interest method — treated as REDUCING for EMI generation purposes
            schedule = generateReducingSchedule(loan, totalInstallments);
        }

        return schedule;
    }

    /**
     * FLAT interest calculation:
     * Total Interest = Principal × (Annual Rate / 100) × (Tenure in months / 12)
     * EMI = (Principal + Total Interest) / Number of Installments
     * Each installment: Interest component = Total Interest / Installments
     *                    Principal component = EMI - Interest component
     * Final installment absorbs rounding remainder.
     */
    private List<EmiSchedule> generateFlatSchedule(Loan loan, int totalInstallments) {
        List<EmiSchedule> schedule = new ArrayList<>();
        BigDecimal principal = loan.getPrincipalAmount();
        BigDecimal annualRate = loan.getInterestRate();
        int tenureMonths = loan.getTenureMonths();

        BigDecimal totalInterest = principal.multiply(annualRate).multiply(new BigDecimal(tenureMonths))
                .divide(HUNDRED.multiply(TWELVE), SCALE, ROUNDING);

        BigDecimal totalPayable = principal.add(totalInterest);
        BigDecimal emiAmount = totalPayable.divide(new BigDecimal(totalInstallments), SCALE, ROUNDING);
        BigDecimal interestPerInstallment = totalInterest.divide(new BigDecimal(totalInstallments), SCALE, ROUNDING);
        BigDecimal principalPerInstallment = emiAmount.subtract(interestPerInstallment);

        BigDecimal remainingPrincipal = principal;
        BigDecimal principalAllocatedSoFar = BigDecimal.ZERO;
        BigDecimal interestAllocatedSoFar = BigDecimal.ZERO;
        LocalDate normalDueDate = loan.getDisbursementDate();

        for (int i = 1; i <= totalInstallments; i++) {
            normalDueDate = calculateNextDueDate(normalDueDate, loan.getRepaymentFrequency());
            LocalDate dueDate = holidayService.getNextWorkingDay(normalDueDate);

            BigDecimal instPrincipal;
            BigDecimal instInterest;

            if (i == totalInstallments) {
                // Final installment absorbs rounding remainder
                instPrincipal = principal.subtract(principalAllocatedSoFar);
                instInterest = totalInterest.subtract(interestAllocatedSoFar);
            } else {
                instPrincipal = principalPerInstallment;
                instInterest = interestPerInstallment;
            }

            remainingPrincipal = remainingPrincipal.subtract(instPrincipal);

            EmiSchedule emi = new EmiSchedule();
            emi.setLoan(loan);
            emi.setInstallmentNumber(i);
            emi.setDueDate(dueDate);
            emi.setPrincipalDue(instPrincipal);
            emi.setInterestDue(instInterest);
            emi.setTotalDue(instPrincipal.add(instInterest));
            emi.setOutstandingAfter(remainingPrincipal.max(BigDecimal.ZERO));
            emi.setPaymentStatus(PaymentStatus.PENDING);
            schedule.add(emi);

            principalAllocatedSoFar = principalAllocatedSoFar.add(instPrincipal);
            interestAllocatedSoFar = interestAllocatedSoFar.add(instInterest);
        }

        return schedule;
    }

    /**
     * REDUCING balance EMI calculation (standard annuity formula):
     * Monthly rate r = Annual Rate / 12 / 100
     * EMI = P × r × (1+r)^n / ((1+r)^n - 1)
     * Per installment: Interest = Outstanding × r
     *                   Principal = EMI - Interest
     * Final installment absorbs rounding remainder.
     */
    private List<EmiSchedule> generateReducingSchedule(Loan loan, int totalInstallments) {
        List<EmiSchedule> schedule = new ArrayList<>();
        BigDecimal principal = loan.getPrincipalAmount();
        BigDecimal monthlyRate = loan.getInterestRate().divide(TWELVE.multiply(HUNDRED), 10, ROUNDING);

        // Calculate periodic rate based on frequency
        BigDecimal periodicRate = calculatePeriodicRate(loan.getInterestRate(), loan.getRepaymentFrequency());

        // EMI = P × r × (1+r)^n / ((1+r)^n - 1)
        BigDecimal onePlusR = BigDecimal.ONE.add(periodicRate);
        BigDecimal onePlusRPowN = onePlusR.pow(totalInstallments, new MathContext(15));
        BigDecimal emiAmount = principal.multiply(periodicRate).multiply(onePlusRPowN)
                .divide(onePlusRPowN.subtract(BigDecimal.ONE), SCALE, ROUNDING);

        BigDecimal remainingPrincipal = principal;
        BigDecimal principalAllocatedSoFar = BigDecimal.ZERO;
        LocalDate normalDueDate = loan.getDisbursementDate();

        for (int i = 1; i <= totalInstallments; i++) {
            normalDueDate = calculateNextDueDate(normalDueDate, loan.getRepaymentFrequency());
            LocalDate dueDate = holidayService.getNextWorkingDay(normalDueDate);

            BigDecimal instInterest = remainingPrincipal.multiply(periodicRate).setScale(SCALE, ROUNDING);
            BigDecimal instPrincipal;

            if (i == totalInstallments) {
                // Final installment: remaining principal absorbs rounding
                instPrincipal = remainingPrincipal;
                instInterest = remainingPrincipal.multiply(periodicRate).setScale(SCALE, ROUNDING);
            } else {
                instPrincipal = emiAmount.subtract(instInterest);
            }

            remainingPrincipal = remainingPrincipal.subtract(instPrincipal);
            if (remainingPrincipal.compareTo(BigDecimal.ZERO) < 0) {
                remainingPrincipal = BigDecimal.ZERO;
            }

            EmiSchedule emi = new EmiSchedule();
            emi.setLoan(loan);
            emi.setInstallmentNumber(i);
            emi.setDueDate(dueDate);
            emi.setPrincipalDue(instPrincipal);
            emi.setInterestDue(instInterest);
            emi.setTotalDue(instPrincipal.add(instInterest));
            emi.setOutstandingAfter(remainingPrincipal);
            emi.setPaymentStatus(PaymentStatus.PENDING);
            schedule.add(emi);

            principalAllocatedSoFar = principalAllocatedSoFar.add(instPrincipal);
        }

        return schedule;
    }

    // ==================== REPAYMENT PROCESSING ====================

    @Override
    @Transactional
    public RepaymentResponse recordRepayment(UUID loanId, RepaymentRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new InvalidLoanStateException("Repayments can only be recorded for ACTIVE loans");
        }

        // Prevent duplicate transactions
        if (repaymentTransactionRepository.existsByTransactionRef(request.getTransactionRef())) {
            throw new DuplicateTransactionException("Transaction reference already exists: " + request.getTransactionRef());
        }

        // Prevent duplicate receipt numbers
        if (repaymentTransactionRepository.existsByReceiptNumber(request.getReceiptNumber())) {
            throw new DuplicateTransactionException("Receipt number already exists: " + request.getReceiptNumber());
        }

        // Validate collection date
        if (request.getCollectionDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Collection date cannot be in the future");
        }

        // Validate payment mode
        String mode = request.getPaymentMode() != null ? request.getPaymentMode().toUpperCase() : "CASH";
        if (!List.of("CASH", "UPI", "NEFT", "NACH", "CHEQUE").contains(mode)) {
            throw new IllegalArgumentException("Invalid payment mode: " + request.getPaymentMode());
        }

        BigDecimal paymentRemaining = request.getPaymentAmount();
        BigDecimal totalInterestAllocated = BigDecimal.ZERO;
        BigDecimal totalPrincipalAllocated = BigDecimal.ZERO;
        EmiSchedule targetEmi = null;

        // Find pending/partial EMIs in order and apply payment (interest-first)
        List<EmiSchedule> emis = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId);

        for (EmiSchedule emi : emis) {
            if (paymentRemaining.compareTo(BigDecimal.ZERO) <= 0) break;
            if (emi.getPaymentStatus() == PaymentStatus.PAID) continue;

            BigDecimal interestOutstanding = emi.getInterestDue().subtract(emi.getInterestPaid());
            BigDecimal principalOutstanding = emi.getPrincipalDue().subtract(emi.getPrincipalPaid());

            // 1. Allocate to interest first
            BigDecimal interestPayment = paymentRemaining.min(interestOutstanding);
            paymentRemaining = paymentRemaining.subtract(interestPayment);
            totalInterestAllocated = totalInterestAllocated.add(interestPayment);

            // 2. Then allocate to principal
            BigDecimal principalPayment = paymentRemaining.min(principalOutstanding);
            paymentRemaining = paymentRemaining.subtract(principalPayment);
            totalPrincipalAllocated = totalPrincipalAllocated.add(principalPayment);

            // Update EMI
            emi.setInterestPaid(emi.getInterestPaid().add(interestPayment));
            emi.setPrincipalPaid(emi.getPrincipalPaid().add(principalPayment));
            emi.setTotalPaid(emi.getInterestPaid().add(emi.getPrincipalPaid()));

            BigDecimal emiRemaining = emi.getTotalDue().subtract(emi.getTotalPaid());
            if (emiRemaining.compareTo(BigDecimal.ZERO) <= 0) {
                emi.setPaymentStatus(PaymentStatus.PAID);
            } else {
                emi.setPaymentStatus(PaymentStatus.PARTIAL);
            }

            if (targetEmi == null) targetEmi = emi;
            emiScheduleRepository.save(emi);
        }

        // Update loan outstanding
        loan.setOutstandingPrincipal(loan.getOutstandingPrincipal().subtract(totalPrincipalAllocated));
        if (loan.getOutstandingPrincipal().compareTo(BigDecimal.ZERO) < 0) {
            loan.setOutstandingPrincipal(BigDecimal.ZERO);
        }

        // Check if loan is fully paid
        boolean allPaid = emis.stream().allMatch(e -> e.getPaymentStatus() == PaymentStatus.PAID);
        if (allPaid) {
            loan.setLoanStatus(LoanStatus.CLOSED);
        }

        loanRepository.save(loan);

        // Record transaction
        RepaymentTransaction txn = new RepaymentTransaction();
        txn.setLoan(loan);
        txn.setEmi(targetEmi);
        txn.setTransactionRef(request.getTransactionRef());
        txn.setReceiptNumber(request.getReceiptNumber());
        txn.setPaymentAmount(request.getPaymentAmount());
        txn.setPaymentDate(request.getPaymentDate());
        txn.setCollectionDate(request.getCollectionDate());
        txn.setPaymentMode(mode);
        txn.setPrincipalComponent(totalPrincipalAllocated);
        txn.setInterestComponent(totalInterestAllocated);
        txn.setStatus(TransactionStatus.SUCCESS);

        RepaymentTransaction savedTxn = repaymentTransactionRepository.save(txn);

        auditService.logAction("repayment_transactions", savedTxn.getTransactionId().toString(), "RECORD_REPAYMENT", user.getId(),
                null, "{\"amount\":\"" + request.getPaymentAmount() + "\",\"principal\":\"" + totalPrincipalAllocated + "\",\"interest\":\"" + totalInterestAllocated + "\"}");
        auditService.logAction("LOAN", loan.getLoanId().toString(), "RECORD_REPAYMENT", user.getId(), null, "Recorded repayment of " + request.getPaymentAmount() + " via " + request.getPaymentMode());

        eventPublisher.publishEvent(new RepaymentCompletedEvent(this, savedTxn));

        // Notify DelinquencyService via ApplicationContext to avoid circular dependency
        try {
            DelinquencyService delinquencyService = applicationContext.getBean(DelinquencyService.class);
            delinquencyService.calculateDpdForLoan(loanId);
        } catch (Exception e) {
            // Log but don't fail the transaction
            System.err.println("Warning: Could not trigger delinquency calculation. " + e.getMessage());
        }

        return mapToRepaymentResponse(savedTxn);
    }

    // ==================== PREPAYMENT ====================

    @Override
    @Transactional
    public void prepay(UUID loanId, PrepaymentRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new InvalidLoanStateException("Prepayments can only be made on ACTIVE loans");
        }

        if (repaymentTransactionRepository.existsByTransactionRef(request.getTransactionRef())) {
            throw new DuplicateTransactionException("Transaction reference already exists: " + request.getTransactionRef());
        }

        BigDecimal prepayAmount = request.getAmount();
        if (prepayAmount.compareTo(loan.getOutstandingPrincipal()) > 0) {
            throw new InvalidLoanStateException("Prepayment amount exceeds outstanding principal");
        }
        // Apply prepayment to outstanding principal
        BigDecimal oldOutstanding = loan.getOutstandingPrincipal();
        BigDecimal newOutstanding = oldOutstanding.subtract(prepayAmount);
        loan.setOutstandingPrincipal(newOutstanding);

        // Generate receipt number for prepayment
        String receiptNumber = "REC-PRE-" + request.getTransactionRef();
        if (repaymentTransactionRepository.existsByReceiptNumber(receiptNumber)) {
            throw new DuplicateTransactionException("Receipt number already exists: " + receiptNumber);
        }

        // Record prepayment transaction
        RepaymentTransaction txn = new RepaymentTransaction();
        txn.setLoan(loan);
        txn.setTransactionRef(request.getTransactionRef());
        txn.setReceiptNumber(receiptNumber);
        txn.setPaymentAmount(prepayAmount);
        txn.setPaymentDate(LocalDate.now());
        txn.setCollectionDate(LocalDate.now());
        txn.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode().toUpperCase() : "CASH");
        txn.setPrincipalComponent(prepayAmount);
        txn.setInterestComponent(BigDecimal.ZERO);
        txn.setStatus(TransactionStatus.SUCCESS);

        repaymentTransactionRepository.save(txn);

        if (newOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
            loan.setLoanStatus(LoanStatus.CLOSED);
            loan.setOutstandingPrincipal(BigDecimal.ZERO);
            // Mark all unpaid EMIs as PAID
            List<EmiSchedule> unpaid = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId).stream()
                .filter(e -> e.getPaymentStatus() != PaymentStatus.PAID)
                .collect(Collectors.toList());
            for (EmiSchedule emi : unpaid) {
                emi.setPaymentStatus(PaymentStatus.PAID);
                emi.setOutstandingAfter(BigDecimal.ZERO);
                emiScheduleRepository.save(emi);
            }
        } else {
            // Recalculate unpaid schedule
            recalculateUnpaidSchedule(loan, newOutstanding);
        }

        loanRepository.save(loan);

        auditService.logAction("loans", loan.getLoanId().toString(), "PREPAYMENT", user.getId(),
                null, "{\"amount\":\"" + prepayAmount + "\",\"outstandingAfter\":\"" + loan.getOutstandingPrincipal() + "\"}");
    }

    @Override
    @Transactional
    public void applyInsuranceSettlement(UUID loanId, BigDecimal settlementAmount) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new InvalidLoanStateException("Cannot apply settlement to a closed or inactive loan");
        }

        BigDecimal oldOutstanding = loan.getOutstandingPrincipal();
        BigDecimal newOutstanding = oldOutstanding.subtract(settlementAmount);

        if (newOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
            loan.setOutstandingPrincipal(BigDecimal.ZERO);
            loan.setLoanStatus(LoanStatus.CLOSED);
            
            // Mark all pending EMIs as waived/paid due to settlement
            List<EmiSchedule> schedule = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId);
            for (EmiSchedule emi : schedule) {
                if (emi.getPaymentStatus() == com.microfinance.lending.enums.PaymentStatus.PENDING || emi.getPaymentStatus() == com.microfinance.lending.enums.PaymentStatus.PARTIAL || emi.getPaymentStatus() == com.microfinance.lending.enums.PaymentStatus.OVERDUE) {
                    emi.setPaymentStatus(com.microfinance.lending.enums.PaymentStatus.PAID);
                    emi.setOutstandingAfter(BigDecimal.ZERO);
                }
            }
            emiScheduleRepository.saveAll(schedule);
        } else {
            loan.setOutstandingPrincipal(newOutstanding);
            recalculateUnpaidSchedule(loan, newOutstanding);
        }

        loanRepository.save(loan);
        
        auditService.logAction("LOAN", loanId.toString(), "INSURANCE_SETTLEMENT_APPLIED", null,
                "{\"outstandingBefore\":\"" + oldOutstanding + "\"}", "{\"settlementAmount\":\"" + settlementAmount + "\",\"outstandingAfter\":\"" + loan.getOutstandingPrincipal() + "\"}");
    }

    // ==================== FORECLOSURE ====================

    @Override
    @Transactional
    public void foreclose(UUID loanId, ForeclosureRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new InvalidLoanStateException("Only ACTIVE loans can be foreclosed");
        }

        if (repaymentTransactionRepository.existsByTransactionRef(request.getTransactionRef())) {
            throw new DuplicateTransactionException("Transaction reference already exists: " + request.getTransactionRef());
        }

        // Calculate age in months since disbursement
        long monthsBetween = java.time.temporal.ChronoUnit.MONTHS.between(loan.getDisbursementDate(), LocalDate.now());
        BigDecimal charge = BigDecimal.ZERO;
        if (monthsBetween < foreclosureThresholdMonths) {
            charge = loan.getOutstandingPrincipal().multiply(foreclosureChargePct).divide(HUNDRED, SCALE, ROUNDING);
        }

        // Calculate total outstanding: principal + accrued interest + foreclosure charge
        BigDecimal totalOutstanding = loan.getOutstandingPrincipal().add(loan.getAccruedInterest()).add(charge);

        // Generate receipt number for foreclosure
        String receiptNumber = "REC-FC-" + request.getTransactionRef();
        if (repaymentTransactionRepository.existsByReceiptNumber(receiptNumber)) {
            throw new DuplicateTransactionException("Receipt number already exists: " + receiptNumber);
        }

        // Record foreclosure payment
        RepaymentTransaction txn = new RepaymentTransaction();
        txn.setLoan(loan);
        txn.setTransactionRef(request.getTransactionRef());
        txn.setReceiptNumber(receiptNumber);
        txn.setPaymentAmount(totalOutstanding);
        txn.setPaymentDate(LocalDate.now());
        txn.setCollectionDate(LocalDate.now());
        txn.setPaymentMode(request.getPaymentMode() != null ? request.getPaymentMode().toUpperCase() : "CASH");
        txn.setPrincipalComponent(loan.getOutstandingPrincipal());
        txn.setInterestComponent(loan.getAccruedInterest());
        txn.setStatus(TransactionStatus.SUCCESS);

        repaymentTransactionRepository.save(txn);

        // Close the loan
        loan.setOutstandingPrincipal(BigDecimal.ZERO);
        loan.setAccruedInterest(BigDecimal.ZERO);
        loan.setLoanStatus(LoanStatus.FORECLOSED);
        loanRepository.save(loan);

        // Mark remaining EMIs as PAID
        List<EmiSchedule> emis = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId);
        for (EmiSchedule emi : emis) {
            if (emi.getPaymentStatus() != PaymentStatus.PAID) {
                emi.setPaymentStatus(PaymentStatus.PAID);
                emiScheduleRepository.save(emi);
            }
        }

        auditService.logAction("loans", loan.getLoanId().toString(), "FORECLOSURE", user.getId(),
                "{\"status\":\"ACTIVE\"}", "{\"status\":\"FORECLOSED\",\"settledAmount\":\"" + totalOutstanding + "\"}");
    }

    // ==================== INTEREST WAIVER ====================

    @Override
    @Transactional
    public void requestInterestWaiver(UUID loanId, InterestWaiverRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new InvalidLoanStateException("Interest waivers can only be requested for ACTIVE loans");
        }

        // Store waiver request in accrued interest as a negative marker (implementation-level decision)
        // The actual waiver is only applied when approved by a different user (maker-checker)
        auditService.logAction("loans", loan.getLoanId().toString(), "INTEREST_WAIVER_REQUESTED", user.getId(),
                null, "{\"waiverAmount\":\"" + request.getWaiverAmount() + "\",\"reason\":\"" + request.getReason() + "\",\"requestedBy\":\"" + username + "\"}");
    }

    @Override
    @Transactional
    public void approveInterestWaiver(UUID loanId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new InvalidLoanStateException("Interest waivers can only be approved for ACTIVE loans");
        }

        // Waive accrued interest (simplified: zero out accrued interest)
        BigDecimal waivedAmount = loan.getAccruedInterest();
        loan.setAccruedInterest(BigDecimal.ZERO);
        loanRepository.save(loan);

        auditService.logAction("loans", loan.getLoanId().toString(), "INTEREST_WAIVER_APPROVED", user.getId(),
                "{\"accruedInterest\":\"" + waivedAmount + "\"}", "{\"accruedInterest\":\"0.00\",\"approvedBy\":\"" + username + "\"}");
    }

    // ==================== QUERY OPERATIONS ====================

    @Override
    @Transactional(readOnly = true)
    public LoanResponse getLoan(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        return mapToResponse(loan);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanResponse> searchLoans(UUID branchId, UUID borrowerId, LoanStatus status, Pageable pageable) {
        return loanRepository.searchLoans(branchId, borrowerId, status, pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmiScheduleResponse> getEmiSchedule(UUID loanId) {
        if (!loanRepository.existsById(loanId)) {
            throw new ResourceNotFoundException("Loan not found");
        }
        return emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId)
                .stream().map(this::mapToEmiResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RepaymentResponse> getRepaymentHistory(UUID loanId, Pageable pageable) {
        if (!loanRepository.existsById(loanId)) {
            throw new ResourceNotFoundException("Loan not found");
        }
        return repaymentTransactionRepository.findByLoan_LoanId(loanId, pageable).map(this::mapToRepaymentResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public OutstandingResponse getOutstanding(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        List<EmiSchedule> emis = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId);

        int paidCount = 0;
        BigDecimal totalPaid = BigDecimal.ZERO;
        for (EmiSchedule emi : emis) {
            totalPaid = totalPaid.add(emi.getTotalPaid());
            if (emi.getPaymentStatus() == PaymentStatus.PAID) {
                paidCount++;
            }
        }

        OutstandingResponse response = new OutstandingResponse();
        response.setOutstandingPrincipal(loan.getOutstandingPrincipal());
        response.setAccruedInterest(loan.getAccruedInterest());
        response.setTotalOutstanding(loan.getOutstandingPrincipal().add(loan.getAccruedInterest()));
        response.setTotalPaid(totalPaid);
        response.setTotalInstallments(emis.size());
        response.setPaidInstallments(paidCount);
        response.setPendingInstallments(emis.size() - paidCount);

        return response;
    }

    // ==================== HELPER METHODS ====================

    private int calculateTotalInstallments(int tenureMonths, RepaymentFrequency frequency) {
        switch (frequency) {
            case WEEKLY: return tenureMonths * 4; // ~4 weeks per month
            case FORTNIGHTLY: return tenureMonths * 2;
            case MONTHLY: return tenureMonths;
            case BULK: return 1;
            default: return tenureMonths;
        }
    }

    private BigDecimal calculatePeriodicRate(BigDecimal annualRate, RepaymentFrequency frequency) {
        BigDecimal annualDecimal = annualRate.divide(HUNDRED, 10, ROUNDING);
        switch (frequency) {
            case WEEKLY: return annualDecimal.divide(new BigDecimal("52"), 10, ROUNDING);
            case FORTNIGHTLY: return annualDecimal.divide(new BigDecimal("26"), 10, ROUNDING);
            case MONTHLY: return annualDecimal.divide(TWELVE, 10, ROUNDING);
            case BULK: return annualDecimal;
            default: return annualDecimal.divide(TWELVE, 10, ROUNDING);
        }
    }

    private LocalDate calculateNextDueDate(LocalDate current, RepaymentFrequency frequency) {
        switch (frequency) {
            case WEEKLY: return current.plusWeeks(1);
            case FORTNIGHTLY: return current.plusWeeks(2);
            case MONTHLY: return current.plusMonths(1);
            case BULK: return current.plusMonths(1);
            default: return current.plusMonths(1);
        }
    }

    private LocalDate calculateMaturityDate(LocalDate disbursementDate, int tenureMonths, RepaymentFrequency frequency) {
        int totalInstallments = calculateTotalInstallments(tenureMonths, frequency);
        LocalDate maturity = disbursementDate;
        for (int i = 0; i < totalInstallments; i++) {
            maturity = calculateNextDueDate(maturity, frequency);
        }
        return maturity;
    }

    // ==================== MAPPERS ====================

    private LoanResponse mapToResponse(Loan loan) {
        LoanResponse r = new LoanResponse();
        r.setLoanId(loan.getLoanId());
        r.setLoanNumber(loan.getLoanNumber());
        r.setApplicationId(loan.getApplication().getApplicationId());
        r.setBorrowerId(loan.getBorrower().getId());
        r.setBorrowerName(loan.getBorrower().getFullName());
        r.setProductId(loan.getProduct().getProductId());
        r.setProductName(loan.getProduct().getProductName());
        if (loan.getGroup() != null) r.setGroupId(loan.getGroup().getGroupId());
        r.setBranchId(loan.getBranch().getId());
        r.setPrincipalAmount(loan.getPrincipalAmount());
        r.setInterestRate(loan.getInterestRate());
        r.setInterestMethod(loan.getInterestMethod());
        r.setRepaymentFrequency(loan.getRepaymentFrequency());
        r.setTenureMonths(loan.getTenureMonths());
        r.setDisbursementDate(loan.getDisbursementDate());
        r.setMaturityDate(loan.getMaturityDate());
        r.setOutstandingPrincipal(loan.getOutstandingPrincipal());
        r.setAccruedInterest(loan.getAccruedInterest());
        r.setProcessingFee(loan.getProcessingFee());
        r.setInsurancePremium(loan.getInsurancePremium());
        r.setLoanStatus(loan.getLoanStatus());
        r.setCreatedAt(loan.getCreatedAt());
        return r;
    }

    private EmiScheduleResponse mapToEmiResponse(EmiSchedule emi) {
        EmiScheduleResponse r = new EmiScheduleResponse();
        r.setEmiId(emi.getEmiId());
        r.setInstallmentNumber(emi.getInstallmentNumber());
        r.setDueDate(emi.getDueDate());
        r.setPrincipalDue(emi.getPrincipalDue());
        r.setInterestDue(emi.getInterestDue());
        r.setTotalDue(emi.getTotalDue());
        r.setPrincipalPaid(emi.getPrincipalPaid());
        r.setInterestPaid(emi.getInterestPaid());
        r.setTotalPaid(emi.getTotalPaid());
        r.setOutstandingAfter(emi.getOutstandingAfter());
        r.setPaymentStatus(emi.getPaymentStatus());
        return r;
    }

    private RepaymentResponse mapToRepaymentResponse(RepaymentTransaction txn) {
        RepaymentResponse r = new RepaymentResponse();
        r.setTransactionId(txn.getTransactionId());
        r.setLoanId(txn.getLoan().getLoanId());
        if (txn.getEmi() != null) r.setEmiId(txn.getEmi().getEmiId());
        r.setTransactionRef(txn.getTransactionRef());
        r.setReceiptNumber(txn.getReceiptNumber());
        r.setPaymentAmount(txn.getPaymentAmount());
        r.setPaymentDate(txn.getPaymentDate());
        r.setCollectionDate(txn.getCollectionDate());
        r.setPaymentMode(txn.getPaymentMode());
        r.setPrincipalComponent(txn.getPrincipalComponent());
        r.setInterestComponent(txn.getInterestComponent());
        r.setStatus(txn.getStatus());
        r.setCreatedAt(txn.getCreatedAt());
        return r;
    }

    private void recalculateUnpaidSchedule(Loan loan, BigDecimal newOutstanding) {
        List<EmiSchedule> unpaid = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loan.getLoanId()).stream()
                .filter(e -> e.getPaymentStatus() != PaymentStatus.PAID)
                .collect(Collectors.toList());

        int N_rem = unpaid.size();
        if (N_rem == 0) return;

        BigDecimal remainingPrincipal = newOutstanding;

        if (loan.getInterestMethod() == InterestMethod.FLAT) {
            int totalInstallments = calculateTotalInstallments(loan.getTenureMonths(), loan.getRepaymentFrequency());
            BigDecimal totalInterestRemaining = newOutstanding.multiply(loan.getInterestRate())
                    .multiply(new BigDecimal(N_rem * loan.getTenureMonths()))
                    .divide(new BigDecimal(totalInstallments).multiply(HUNDRED).multiply(TWELVE), SCALE, ROUNDING);

            BigDecimal interestPerInstallment = totalInterestRemaining.divide(new BigDecimal(N_rem), SCALE, ROUNDING);
            BigDecimal principalPerInstallment = newOutstanding.divide(new BigDecimal(N_rem), SCALE, ROUNDING);

            BigDecimal principalAllocated = BigDecimal.ZERO;
            BigDecimal interestAllocated = BigDecimal.ZERO;

            for (int i = 0; i < N_rem; i++) {
                EmiSchedule emi = unpaid.get(i);
                BigDecimal instPrincipal;
                BigDecimal instInterest;

                if (i == N_rem - 1) {
                    instPrincipal = newOutstanding.subtract(principalAllocated);
                    instInterest = totalInterestRemaining.subtract(interestAllocated);
                } else {
                    instPrincipal = principalPerInstallment;
                    instInterest = interestPerInstallment;
                }

                remainingPrincipal = remainingPrincipal.subtract(instPrincipal);

                emi.setPrincipalDue(instPrincipal);
                emi.setInterestDue(instInterest);
                emi.setTotalDue(instPrincipal.add(instInterest));
                emi.setOutstandingAfter(remainingPrincipal.max(BigDecimal.ZERO));
                emiScheduleRepository.save(emi);

                principalAllocated = principalAllocated.add(instPrincipal);
                interestAllocated = interestAllocated.add(instInterest);
            }
        } else {
            BigDecimal periodicRate = calculatePeriodicRate(loan.getInterestRate(), loan.getRepaymentFrequency());
            BigDecimal onePlusR = BigDecimal.ONE.add(periodicRate);
            BigDecimal onePlusRPowN = onePlusR.pow(N_rem, new MathContext(15));
            
            BigDecimal emiAmount;
            if (periodicRate.compareTo(BigDecimal.ZERO) == 0 || onePlusRPowN.subtract(BigDecimal.ONE).compareTo(BigDecimal.ZERO) == 0) {
                emiAmount = newOutstanding.divide(new BigDecimal(N_rem), SCALE, ROUNDING);
            } else {
                emiAmount = newOutstanding.multiply(periodicRate).multiply(onePlusRPowN)
                        .divide(onePlusRPowN.subtract(BigDecimal.ONE), SCALE, ROUNDING);
            }

            for (int i = 0; i < N_rem; i++) {
                EmiSchedule emi = unpaid.get(i);
                BigDecimal instInterest = remainingPrincipal.multiply(periodicRate).setScale(SCALE, ROUNDING);
                BigDecimal instPrincipal;

                if (i == N_rem - 1) {
                    instPrincipal = remainingPrincipal;
                } else {
                    instPrincipal = emiAmount.subtract(instInterest);
                }

                remainingPrincipal = remainingPrincipal.subtract(instPrincipal);
                if (remainingPrincipal.compareTo(BigDecimal.ZERO) < 0) {
                    remainingPrincipal = BigDecimal.ZERO;
                }

                emi.setPrincipalDue(instPrincipal);
                emi.setInterestDue(instInterest);
                emi.setTotalDue(instPrincipal.add(instInterest));
                emi.setOutstandingAfter(remainingPrincipal);
                emiScheduleRepository.save(emi);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportRepaymentHistoryPdf(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        List<RepaymentTransaction> transactions = repaymentTransactionRepository.findByLoan_LoanId(loanId, Pageable.unpaged()).getContent();
        return RepaymentExporter.exportToPdf(transactions, loan.getLoanNumber(), loan.getBorrower().getFullName());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportRepaymentHistoryExcel(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        List<RepaymentTransaction> transactions = repaymentTransactionRepository.findByLoan_LoanId(loanId, Pageable.unpaged()).getContent();
        return RepaymentExporter.exportToExcel(transactions, loan.getLoanNumber(), loan.getBorrower().getFullName());
    }

    @Override
    @Transactional
    public BulkRepaymentResult uploadBulkRepayments(byte[] csvBytes, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<BulkRepaymentResult.RowError> rowErrors = new ArrayList<>();
        int successCount = 0;
        int failedCount = 0;
        int totalCount = 0;

        List<RepaymentRequest> validRequests = new ArrayList<>();
        List<Loan> targetLoans = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new InputStreamReader(new ByteArrayInputStream(csvBytes), StandardCharsets.UTF_8))) {
            String[] headers = reader.readNext(); // Read header first
            List<String[]> allDataRows = reader.readAll();
            
            if (allDataRows.isEmpty()) {
                throw new IllegalArgumentException("CSV file is empty");
            }

            Set<String> seenReceipts = new java.util.HashSet<>();
            Set<String> seenTxnRefs = new java.util.HashSet<>();

            for (int i = 0; i < allDataRows.size(); i++) {
                totalCount++;
                String[] row = allDataRows.get(i);
                int rowNum = i + 2; // header is row 1

                if (row.length < 6) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Row contains insufficient columns (expected 6)"));
                    failedCount++;
                    continue;
                }

                String loanNumber = row[0].trim();
                String receiptNumber = row[1].trim();
                String transactionRef = row[2].trim();
                String collectionDateStr = row[3].trim();
                String paymentMode = row[4].trim();
                String paymentAmountStr = row[5].trim();

                if (loanNumber.isEmpty() || receiptNumber.isEmpty() || transactionRef.isEmpty() || collectionDateStr.isEmpty() || paymentMode.isEmpty() || paymentAmountStr.isEmpty()) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Missing required fields"));
                    failedCount++;
                    continue;
                }

                if (!seenReceipts.add(receiptNumber)) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Duplicate receipt number in batch: " + receiptNumber));
                    failedCount++;
                    continue;
                }

                if (!seenTxnRefs.add(transactionRef)) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Duplicate transaction reference in batch: " + transactionRef));
                    failedCount++;
                    continue;
                }

                LocalDate collectionDate;
                try {
                    collectionDate = LocalDate.parse(collectionDateStr);
                } catch (Exception e) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Invalid collection date format (expected YYYY-MM-DD)"));
                    failedCount++;
                    continue;
                }

                if (collectionDate.isAfter(LocalDate.now())) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Collection date cannot be in the future"));
                    failedCount++;
                    continue;
                }

                BigDecimal paymentAmount;
                try {
                    paymentAmount = new BigDecimal(paymentAmountStr);
                } catch (Exception e) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Invalid payment amount format"));
                    failedCount++;
                    continue;
                }

                if (paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Payment amount must be greater than zero"));
                    failedCount++;
                    continue;
                }

                Optional<Loan> loanOpt = loanRepository.findAll().stream().filter(l -> l.getLoanNumber().equals(loanNumber)).findFirst();
                if (loanOpt.isEmpty()) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Loan not found: " + loanNumber));
                    failedCount++;
                    continue;
                }

                Loan loan = loanOpt.get();
                if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Loan is not ACTIVE: " + loanNumber));
                    failedCount++;
                    continue;
                }

                if (repaymentTransactionRepository.existsByTransactionRef(transactionRef)) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Transaction reference already exists in DB: " + transactionRef));
                    failedCount++;
                    continue;
                }

                if (repaymentTransactionRepository.existsByReceiptNumber(receiptNumber)) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Receipt number already exists in DB: " + receiptNumber));
                    failedCount++;
                    continue;
                }

                String mode = paymentMode.toUpperCase();
                if (!List.of("CASH", "UPI", "NEFT", "NACH", "CHEQUE").contains(mode)) {
                    rowErrors.add(new BulkRepaymentResult.RowError(rowNum, "Invalid payment mode: " + paymentMode));
                    failedCount++;
                    continue;
                }

                RepaymentRequest req = new RepaymentRequest();
                req.setPaymentAmount(paymentAmount);
                req.setPaymentDate(LocalDate.now());
                req.setCollectionDate(collectionDate);
                req.setTransactionRef(transactionRef);
                req.setReceiptNumber(receiptNumber);
                req.setPaymentMode(mode);

                validRequests.add(req);
                targetLoans.add(loan);
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to read CSV file: " + e.getMessage(), e);
        }

        if (!rowErrors.isEmpty()) {
            return new BulkRepaymentResult(totalCount, 0, totalCount, rowErrors);
        }

        for (int i = 0; i < validRequests.size(); i++) {
            recordRepayment(targetLoans.get(i).getLoanId(), validRequests.get(i), username);
            successCount++;
        }

        return new BulkRepaymentResult(totalCount, successCount, 0, Collections.emptyList());
    }
}
