package com.microfinance.lending.service.impl;

import com.microfinance.lending.entity.EwsScore;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.EmiSchedule;
import com.microfinance.lending.enums.EwsRiskLevel;
import com.microfinance.lending.enums.PaymentStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.EwsScoreRepository;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.EmiScheduleRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.EwsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class EwsServiceImpl implements EwsService {

    private final EwsScoreRepository ewsScoreRepository;
    private final LoanRepository loanRepository;
    private final EmiScheduleRepository emiScheduleRepository;
    private final AuditService auditService;

    public EwsServiceImpl(EwsScoreRepository ewsScoreRepository,
                          LoanRepository loanRepository,
                          EmiScheduleRepository emiScheduleRepository,
                          AuditService auditService) {
        this.ewsScoreRepository = ewsScoreRepository;
        this.loanRepository = loanRepository;
        this.emiScheduleRepository = emiScheduleRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public EwsScore calculateEwsScore(UUID loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));

        List<EmiSchedule> emiList = emiScheduleRepository.findByLoan_LoanIdOrderByInstallmentNumberAsc(loanId);
        LocalDate today = LocalDate.now();

        // 1. DPD Trend Score: 10 pts per 30 days past due
        int dpdTrendScore = 0;
        int maxDpd = 0;
        for (EmiSchedule emi : emiList) {
            if (emi.getPaymentStatus() != PaymentStatus.PAID && emi.getDueDate().isBefore(today)) {
                int dpd = (int) java.time.temporal.ChronoUnit.DAYS.between(emi.getDueDate(), today);
                if (dpd > maxDpd) {
                    maxDpd = dpd;
                }
            }
        }
        if (maxDpd > 0) {
            dpdTrendScore = (maxDpd / 30 + 1) * 10; 
        }

        // 2. Payment Irregularity Score: 5 pts per missed or partial EMI (past due)
        int irregularityScore = 0;
        for (EmiSchedule emi : emiList) {
            if (emi.getDueDate().isBefore(today) && emi.getPaymentStatus() != PaymentStatus.PAID) {
                irregularityScore += 5;
            }
        }

        // 3. Bureau Alert Score: Mock static 0 for now (could integrate with a mock bureau service)
        // If loan has bad credit score initially, we could add points, but this is a dynamic EWS
        // Let's assume 10 pts if DPD > 60 as a mock bureau alert representation
        int bureauScore = maxDpd > 60 ? 10 : 0;

        int totalScore = dpdTrendScore + irregularityScore + bureauScore;

        EwsRiskLevel riskLevel;
        if (totalScore >= 50) {
            riskLevel = EwsRiskLevel.HIGH;
        } else if (totalScore >= 20) {
            riskLevel = EwsRiskLevel.MEDIUM;
        } else {
            riskLevel = EwsRiskLevel.LOW;
        }

        EwsScore score = new EwsScore();
        score.setLoan(loan);
        score.setDpdTrendScore(dpdTrendScore);
        score.setPaymentIrregularityScore(irregularityScore);
        score.setBureauAlertScore(bureauScore);
        score.setTotalScore(totalScore);
        score.setRiskLevel(riskLevel);

        score = ewsScoreRepository.save(score);

        auditService.logAction("LOAN", loan.getLoanId().toString(), "CALCULATE_EWS", null, "EWS Score updated to " + totalScore + " (" + riskLevel + ")");

        return score;
    }

    @Override
    public EwsScore getEwsScore(UUID loanId) {
        return ewsScoreRepository.findTopByLoan_LoanIdOrderByCalculatedAtDesc(loanId)
                .orElseGet(() -> calculateEwsScore(loanId));
    }
}
