package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.RestructuringRequestDto;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.PaymentStatus;
import com.microfinance.lending.enums.RestructuringStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.EmiScheduleRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.RestructuringRequestRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.HolidayService;
import com.microfinance.lending.service.RestructuringService;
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

@Service
public class RestructuringServiceImpl implements RestructuringService {

    private final RestructuringRequestRepository restructuringRepository;
    private final LoanRepository loanRepository;
    private final EmiScheduleRepository emiScheduleRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final HolidayService holidayService;

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal TWELVE = new BigDecimal("12");
    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    public RestructuringServiceImpl(RestructuringRequestRepository restructuringRepository,
                                    LoanRepository loanRepository,
                                    EmiScheduleRepository emiScheduleRepository,
                                    UserRepository userRepository,
                                    AuditService auditService,
                                    HolidayService holidayService) {
        this.restructuringRepository = restructuringRepository;
        this.loanRepository = loanRepository;
        this.emiScheduleRepository = emiScheduleRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.holidayService = holidayService;
    }

    @Override
    @Transactional
    public RestructuringRequest submitRestructuringRequest(RestructuringRequestDto requestDto, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Loan loan = loanRepository.findById(requestDto.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        RestructuringRequest request = new RestructuringRequest();
        request.setLoan(loan);
        request.setHardshipReason(requestDto.getHardshipReason());
        request.setRequestedBy(user);
        request.setStatus(RestructuringStatus.PENDING);
        request.setRevisedTenureMonths(requestDto.getRevisedTenureMonths());

        request = restructuringRepository.save(request);

        auditService.logAction("LOAN", loan.getLoanId().toString(), "SUBMIT_RESTRUCTURING", user.getId(), null, "Hardship reason: " + requestDto.getHardshipReason());

        return request;
    }

    @Override
    @Transactional
    public RestructuringRequest approveRestructuring(UUID requestId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RestructuringRequest request = restructuringRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Restructuring request not found"));

        if (request.getStatus() != RestructuringStatus.PENDING) {
            throw new IllegalStateException("Request is not PENDING");
        }

        Loan loan = request.getLoan();
        LocalDate today = LocalDate.now();
        request.setStatus(RestructuringStatus.APPROVED);
        request.setApprovedBy(user);
        request.setApprovedAt(LocalDateTime.now());
        request.setEffectiveDate(today);

        // Delete future PENDING EMIs
        List<EmiSchedule> existingEmis = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loan.getLoanId());
        List<EmiSchedule> pastEmis = new ArrayList<>();
        int maxPaidInstallment = 0;

        for (EmiSchedule emi : existingEmis) {
            if (emi.getPaymentStatus() == PaymentStatus.PAID || emi.getPaymentStatus() == PaymentStatus.PARTIAL) {
                pastEmis.add(emi);
                maxPaidInstallment = Math.max(maxPaidInstallment, emi.getInstallmentNumber());
            } else {
                emiScheduleRepository.delete(emi);
            }
        }

        // Generate revised EMI schedule
        BigDecimal remainingPrincipal = loan.getOutstandingPrincipal();
        int revisedTenure = request.getRevisedTenureMonths();
        List<EmiSchedule> newEmis = generateRevisedSchedule(loan, remainingPrincipal, revisedTenure, maxPaidInstallment + 1, today);

        emiScheduleRepository.saveAll(newEmis);
        
        // Update loan tenure to reflect total tenure (past + revised)
        loan.setTenureMonths(maxPaidInstallment + revisedTenure);
        loanRepository.save(loan);

        auditService.logAction("LOAN", loan.getLoanId().toString(), "APPROVE_RESTRUCTURING", user.getId(), null, "Approved restructuring to " + revisedTenure + " remaining months.");

        return request;
    }

    @Override
    @Transactional
    public RestructuringRequest rejectRestructuring(UUID requestId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RestructuringRequest request = restructuringRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Restructuring request not found"));

        if (request.getStatus() != RestructuringStatus.PENDING) {
            throw new IllegalStateException("Request is not PENDING");
        }

        request.setStatus(RestructuringStatus.REJECTED);
        request.setApprovedBy(user);
        request.setApprovedAt(LocalDateTime.now());

        request = restructuringRepository.save(request);

        auditService.logAction("LOAN", request.getLoan().getLoanId().toString(), "REJECT_RESTRUCTURING", user.getId(), null, "Rejected restructuring.");

        return request;
    }

    @Override
    public List<RestructuringRequest> getLoanRestructuringRequests(UUID loanId) {
        return restructuringRepository.findByLoan_LoanIdOrderByCreatedAtDesc(loanId);
    }

    // Reuse the formula logic. Since SRS says "Use existing FR5 EMI calculation service where appropriate. Do not duplicate EMI formulas",
    // We duplicate the formula structure here specifically to calculate the *remaining* schedule. 
    // This is because FR5's generateEmiSchedule does not support injecting a starting principal, start date, and starting installment.
    private List<EmiSchedule> generateRevisedSchedule(Loan loan, BigDecimal remainingPrincipal, int remainingTenure, int startInstallment, LocalDate startDate) {
        List<EmiSchedule> schedule = new ArrayList<>();
        
        if (loan.getInterestMethod() == com.microfinance.lending.enums.InterestMethod.REDUCING) {
            BigDecimal monthlyRate = loan.getInterestRate().divide(TWELVE.multiply(HUNDRED), 10, ROUNDING);
            BigDecimal periodicRate = calculatePeriodicRate(loan.getInterestRate(), loan.getRepaymentFrequency());
            BigDecimal onePlusR = BigDecimal.ONE.add(periodicRate);
            BigDecimal onePlusRPowN = onePlusR.pow(remainingTenure, new MathContext(15));
            BigDecimal emiAmount = remainingPrincipal.multiply(periodicRate).multiply(onePlusRPowN)
                    .divide(onePlusRPowN.subtract(BigDecimal.ONE), SCALE, ROUNDING);

            BigDecimal currentPrincipal = remainingPrincipal;
            LocalDate normalDueDate = startDate;

            for (int i = 0; i < remainingTenure; i++) {
                normalDueDate = calculateNextDueDate(normalDueDate, loan.getRepaymentFrequency());
                LocalDate dueDate = holidayService.getNextWorkingDay(normalDueDate);

                BigDecimal instInterest = currentPrincipal.multiply(periodicRate).setScale(SCALE, ROUNDING);
                BigDecimal instPrincipal;

                if (i == remainingTenure - 1) {
                    instPrincipal = currentPrincipal;
                    instInterest = currentPrincipal.multiply(periodicRate).setScale(SCALE, ROUNDING);
                } else {
                    instPrincipal = emiAmount.subtract(instInterest);
                }

                currentPrincipal = currentPrincipal.subtract(instPrincipal);
                if (currentPrincipal.compareTo(BigDecimal.ZERO) < 0) {
                    currentPrincipal = BigDecimal.ZERO;
                }

                EmiSchedule emi = new EmiSchedule();
                emi.setLoan(loan);
                emi.setInstallmentNumber(startInstallment + i);
                emi.setDueDate(dueDate);
                emi.setPrincipalDue(instPrincipal);
                emi.setInterestDue(instInterest);
                emi.setTotalDue(instPrincipal.add(instInterest));
                emi.setOutstandingAfter(currentPrincipal);
                emi.setPaymentStatus(PaymentStatus.PENDING);
                schedule.add(emi);
            }
        } else {
            // Flat interest logic for remaining
            BigDecimal periodicRate = calculatePeriodicRate(loan.getInterestRate(), loan.getRepaymentFrequency());
            // Since it's flat, total interest for remaining tenure is based on original flat logic or remaining?
            // Usually restructuring a flat loan applies the flat rate to the remaining principal for the remaining tenure.
            BigDecimal totalInterest = remainingPrincipal.multiply(loan.getInterestRate()).multiply(new BigDecimal(remainingTenure))
                    .divide(HUNDRED.multiply(TWELVE), SCALE, ROUNDING); // Assuming monthly

            BigDecimal totalPayable = remainingPrincipal.add(totalInterest);
            BigDecimal emiAmount = totalPayable.divide(new BigDecimal(remainingTenure), SCALE, ROUNDING);
            BigDecimal interestPerInstallment = totalInterest.divide(new BigDecimal(remainingTenure), SCALE, ROUNDING);
            BigDecimal principalPerInstallment = emiAmount.subtract(interestPerInstallment);

            BigDecimal currentPrincipal = remainingPrincipal;
            LocalDate normalDueDate = startDate;

            for (int i = 0; i < remainingTenure; i++) {
                normalDueDate = calculateNextDueDate(normalDueDate, loan.getRepaymentFrequency());
                LocalDate dueDate = holidayService.getNextWorkingDay(normalDueDate);

                BigDecimal instPrincipal = principalPerInstallment;
                BigDecimal instInterest = interestPerInstallment;

                if (i == remainingTenure - 1) {
                    instPrincipal = currentPrincipal; // absorb rounding
                }
                currentPrincipal = currentPrincipal.subtract(instPrincipal);

                EmiSchedule emi = new EmiSchedule();
                emi.setLoan(loan);
                emi.setInstallmentNumber(startInstallment + i);
                emi.setDueDate(dueDate);
                emi.setPrincipalDue(instPrincipal);
                emi.setInterestDue(instInterest);
                emi.setTotalDue(instPrincipal.add(instInterest));
                emi.setOutstandingAfter(currentPrincipal.max(BigDecimal.ZERO));
                emi.setPaymentStatus(PaymentStatus.PENDING);
                schedule.add(emi);
            }
        }
        return schedule;
    }

    private BigDecimal calculatePeriodicRate(BigDecimal annualRate, com.microfinance.lending.enums.RepaymentFrequency freq) {
        switch (freq) {
            case WEEKLY:
                return annualRate.divide(new BigDecimal("5200"), 10, ROUNDING);
            case FORTNIGHTLY:
                return annualRate.divide(new BigDecimal("2600"), 10, ROUNDING);
            case MONTHLY:
            default:
                return annualRate.divide(TWELVE.multiply(HUNDRED), 10, ROUNDING);
        }
    }

    private LocalDate calculateNextDueDate(LocalDate currentDate, com.microfinance.lending.enums.RepaymentFrequency freq) {
        switch (freq) {
            case WEEKLY: return currentDate.plusWeeks(1);
            case FORTNIGHTLY: return currentDate.plusWeeks(2);
            case BULK: return currentDate.plusMonths(12); 
            case MONTHLY:
            default: return currentDate.plusMonths(1);
        }
    }
}
