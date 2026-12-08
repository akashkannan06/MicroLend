package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.DelinquencyResponse;
import com.microfinance.lending.dto.ParMetricsResponse;
import com.microfinance.lending.dto.TrendReportResponse;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.DpdBucket;
import com.microfinance.lending.enums.LoanStatus;
import com.microfinance.lending.enums.NpaClassification;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.DelinquencyRecordRepository;
import com.microfinance.lending.repository.EmiScheduleRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.DelinquencyService;
import com.microfinance.lending.service.NpaManagementService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DelinquencyServiceImpl implements DelinquencyService {

    private final LoanRepository loanRepository;
    private final EmiScheduleRepository emiScheduleRepository;
    private final DelinquencyRecordRepository delinquencyRepository;
    private final NpaManagementService npaManagementService;
    private final AuditService auditService;

    public DelinquencyServiceImpl(LoanRepository loanRepository,
                                  EmiScheduleRepository emiScheduleRepository,
                                  DelinquencyRecordRepository delinquencyRepository,
                                  NpaManagementService npaManagementService,
                                  AuditService auditService) {
        this.loanRepository = loanRepository;
        this.emiScheduleRepository = emiScheduleRepository;
        this.delinquencyRepository = delinquencyRepository;
        this.npaManagementService = npaManagementService;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public DelinquencyResponse calculateDpdForLoan(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        if (loan.getLoanStatus() != LoanStatus.ACTIVE) {
            throw new IllegalStateException("Can only calculate DPD for ACTIVE loans.");
        }

        LocalDate today = LocalDate.now();
        List<EmiSchedule> unpaidEmis = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId)
                .stream()
                .filter(emi -> emi.getPaymentStatus() != com.microfinance.lending.enums.PaymentStatus.PAID)
                .filter(emi -> emi.getDueDate().isBefore(today))
                .toList();

        int maxDpd = 0;
        BigDecimal totalOverdue = BigDecimal.ZERO;
        LocalDate firstOverdueDate = null;

        for (EmiSchedule emi : unpaidEmis) {
            int dpd = (int) ChronoUnit.DAYS.between(emi.getDueDate(), today);
            if (dpd > maxDpd) {
                maxDpd = dpd;
            }
            if (firstOverdueDate == null || emi.getDueDate().isBefore(firstOverdueDate)) {
                firstOverdueDate = emi.getDueDate();
            }
            totalOverdue = totalOverdue.add(emi.getTotalDue().subtract(emi.getTotalPaid()));
        }

        DpdBucket bucket = determineBucket(maxDpd);

        DelinquencyRecord record = delinquencyRepository.findByLoan_LoanId(loanId)
                .orElse(new DelinquencyRecord());
        
        boolean isNew = record.getDelinquencyId() == null;
        Integer oldDpd = record.getDaysPastDue();
        
        record.setLoan(loan);
        record.setCalculationDate(today);
        record.setDaysPastDue(maxDpd);
        record.setOverdueAmount(totalOverdue);
        record.setOutstandingPrincipal(loan.getOutstandingPrincipal() != null ? loan.getOutstandingPrincipal() : BigDecimal.ZERO);
        record.setAccruedInterest(BigDecimal.ZERO); // For simplicity, rely on EMIs
        record.setDpdBucket(bucket);
        if (record.getNpaClassification() == null) {
            record.setNpaClassification(NpaClassification.STANDARD);
        }
        record.setFirstOverdueDate(firstOverdueDate);
        
        record = delinquencyRepository.save(record);
        
        // Let NPA service evaluate rules
        npaManagementService.evaluateNpaClassification(record.getDelinquencyId());

        if (isNew || (oldDpd != null && oldDpd != maxDpd)) {
            auditService.logAction(
                    "LOAN",
                    loan.getLoanId().toString(),
                    "CALCULATE_DPD",
                    null,
                    "DPD updated to " + maxDpd
            );
        }

        return mapToResponse(record);
    }

    @Override
    @Transactional
    @Scheduled(cron = "${app.delinquency.cron:0 0 1 * * ?}") // Runs at 1 AM daily by default
    public void runDailyDelinquencyJob() {
        List<Loan> activeLoans = loanRepository.findAll().stream()
                .filter(l -> l.getLoanStatus() == LoanStatus.ACTIVE)
                .toList();

        for (Loan loan : activeLoans) {
            calculateDpdForLoan(loan.getLoanId());
        }
        
        auditService.logAction("SYSTEM", "ALL", "DAILY_DELINQUENCY_JOB", null, "Processed " + activeLoans.size() + " loans.");
    }

    @Override
    @Transactional(readOnly = true)
    public ParMetricsResponse calculateParMetrics(UUID branchId) {
        ParMetricsResponse response = new ParMetricsResponse();
        response.setBranchId(branchId);

        long activeCount = loanRepository.findAll().stream()
                .filter(l -> l.getLoanStatus() == LoanStatus.ACTIVE)
                .filter(l -> branchId == null || l.getBranch().getId().equals(branchId))
                .count();

        BigDecimal totalOutstanding = loanRepository.findAll().stream()
                .filter(l -> l.getLoanStatus() == LoanStatus.ACTIVE)
                .filter(l -> branchId == null || l.getBranch().getId().equals(branchId))
                .map(l -> l.getOutstandingPrincipal() != null ? l.getOutstandingPrincipal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal par30;
        BigDecimal par60;
        BigDecimal par90;

        if (branchId == null) {
            par30 = delinquencyRepository.sumOutstandingPrincipalByDpdGreaterThan(30);
            par60 = delinquencyRepository.sumOutstandingPrincipalByDpdGreaterThan(60);
            par90 = delinquencyRepository.sumOutstandingPrincipalByDpdGreaterThan(90);
        } else {
            par30 = delinquencyRepository.sumOutstandingPrincipalByBranchAndDpdGreaterThan(branchId, 30);
            par60 = delinquencyRepository.sumOutstandingPrincipalByBranchAndDpdGreaterThan(branchId, 60);
            par90 = delinquencyRepository.sumOutstandingPrincipalByBranchAndDpdGreaterThan(branchId, 90);
        }

        if (par30 == null) par30 = BigDecimal.ZERO;
        if (par60 == null) par60 = BigDecimal.ZERO;
        if (par90 == null) par90 = BigDecimal.ZERO;

        response.setTotalActiveLoans(activeCount);
        response.setTotalOutstandingPortfolio(totalOutstanding);
        response.setPar30Amount(par30);
        response.setPar60Amount(par60);
        response.setPar90Amount(par90);

        if (totalOutstanding.compareTo(BigDecimal.ZERO) > 0) {
            response.setPar30Ratio(par30.divide(totalOutstanding, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
            response.setPar60Ratio(par60.divide(totalOutstanding, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
            response.setPar90Ratio(par90.divide(totalOutstanding, 4, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal("100")));
        } else {
            response.setPar30Ratio(BigDecimal.ZERO);
            response.setPar60Ratio(BigDecimal.ZERO);
            response.setPar90Ratio(BigDecimal.ZERO);
        }

        return response;
    }

    @Override
    public TrendReportResponse getDelinquencyTrendReport(UUID branchId, UUID productId, UUID officerId, LocalDate startDate, LocalDate endDate) {
        // Simplified approach: stream all active/delinquent records and aggregate.
        List<DelinquencyRecord> records = delinquencyRepository.findAll();
        
        long totalActive = 0;
        long delinquentCount = 0;
        long npaCount = 0;
        BigDecimal par30 = BigDecimal.ZERO;
        BigDecimal par60 = BigDecimal.ZERO;
        BigDecimal par90 = BigDecimal.ZERO;
        BigDecimal totalOverdue = BigDecimal.ZERO;
        BigDecimal npaOutstanding = BigDecimal.ZERO;

        for (DelinquencyRecord record : records) {
            Loan loan = record.getLoan();
            if (loan.getLoanStatus() == com.microfinance.lending.enums.LoanStatus.CLOSED) continue;
            
            totalActive++;
            
            if (record.getDaysPastDue() > 0) {
                delinquentCount++;
                totalOverdue = totalOverdue.add(record.getOverdueAmount() != null ? record.getOverdueAmount() : BigDecimal.ZERO);
            }
            if (record.getNpaClassification() != NpaClassification.STANDARD) {
                npaCount++;
                npaOutstanding = npaOutstanding.add(record.getOutstandingPrincipal() != null ? record.getOutstandingPrincipal() : BigDecimal.ZERO);
            }

            int dpd = record.getDaysPastDue();
            // Cumulative PAR: PAR30 includes all >30, PAR60 includes all >60, PAR90 includes all >90
            if (dpd > 30) {
                par30 = par30.add(record.getOutstandingPrincipal() != null ? record.getOutstandingPrincipal() : BigDecimal.ZERO);
            }
            if (dpd > 60) {
                par60 = par60.add(record.getOutstandingPrincipal() != null ? record.getOutstandingPrincipal() : BigDecimal.ZERO);
            }
            if (dpd > 90) {
                par90 = par90.add(record.getOutstandingPrincipal() != null ? record.getOutstandingPrincipal() : BigDecimal.ZERO);
            }
        }

        TrendReportResponse report = new TrendReportResponse();
        report.setTotalActiveLoans(totalActive);
        report.setDelinquentLoansCount(delinquentCount);
        report.setNpaCount(npaCount);
        report.setPar30Amount(par30);
        report.setPar60Amount(par60);
        report.setPar90Amount(par90);
        report.setTotalOverdueAmount(totalOverdue);
        report.setNpaOutstandingAmount(npaOutstanding);
        
        return report;
    }

    private DpdBucket determineBucket(int dpd) {
        if (dpd == 0) return DpdBucket.ZERO;
        if (dpd <= 30) return DpdBucket.ONE_TO_THIRTY;
        if (dpd <= 60) return DpdBucket.THIRTY_ONE_TO_SIXTY;
        if (dpd <= 90) return DpdBucket.SIXTY_ONE_TO_NINETY;
        return DpdBucket.NINETY_PLUS;
    }

    private DelinquencyResponse mapToResponse(DelinquencyRecord record) {
        DelinquencyResponse r = new DelinquencyResponse();
        r.setDelinquencyId(record.getDelinquencyId());
        r.setLoanId(record.getLoan().getLoanId());
        r.setBorrowerName(record.getLoan().getBorrower().getFullName());
        r.setCalculationDate(record.getCalculationDate());
        r.setDaysPastDue(record.getDaysPastDue());
        r.setOverdueAmount(record.getOverdueAmount());
        r.setOutstandingPrincipal(record.getOutstandingPrincipal());
        r.setAccruedInterest(record.getAccruedInterest());
        r.setDpdBucket(record.getDpdBucket());
        r.setNpaClassification(record.getNpaClassification());
        r.setFirstOverdueDate(record.getFirstOverdueDate());
        r.setLastPaymentDate(record.getLastPaymentDate());
        r.setUpdatedAt(record.getUpdatedAt());
        return r;
    }
}
