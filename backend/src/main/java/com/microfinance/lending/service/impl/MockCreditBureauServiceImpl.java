package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.CreditAssessmentResponse;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.service.CreditBureauService;
import com.microfinance.lending.service.IndebtednessService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
public class MockCreditBureauServiceImpl implements CreditBureauService {

    private final BorrowerRepository borrowerRepository;
    private final IndebtednessService indebtednessService;

    public MockCreditBureauServiceImpl(BorrowerRepository borrowerRepository, IndebtednessService indebtednessService) {
        this.borrowerRepository = borrowerRepository;
        this.indebtednessService = indebtednessService;
    }

    @Override
    public CreditAssessmentResponse runCreditAssessment(UUID borrowerId) {
        Borrower borrower = borrowerRepository.findById(borrowerId)
                .orElseThrow(() -> new IllegalArgumentException("Borrower not found"));

        boolean isCacheValid = borrower.getCreditBureauDate() != null &&
                ChronoUnit.DAYS.between(borrower.getCreditBureauDate(), LocalDate.now()) <= 30;

        if (!isCacheValid) {
            // Mock API call to CIBIL/Equifax
            int score = new SecureRandom().nextInt(600) + 300; // 300 to 900
            borrower.setCibilScore(score);
            borrower.setCreditBureauDate(LocalDate.now());
            borrowerRepository.save(borrower);
        }

        BigDecimal existingDebt = indebtednessService.getCurrentIndebtedness(borrowerId);
        boolean eligible = indebtednessService.isEligibleForLoan(borrowerId, BigDecimal.ZERO);

        return new CreditAssessmentResponse(
                borrower.getCibilScore(),
                existingDebt,
                eligible,
                isCacheValid ? "Score retrieved from 30-day cache" : "Score fetched from mock bureau"
        );
    }
}
