package com.microfinance.lending.service.impl;

import com.microfinance.lending.service.IndebtednessService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class IndebtednessServiceImpl implements IndebtednessService {

    private static final BigDecimal RBI_INDEBTEDNESS_LIMIT = new BigDecimal("300000.00");

    @Override
    public boolean isEligibleForLoan(UUID borrowerId, BigDecimal requestedAmount) {
        BigDecimal currentIndebtedness = getCurrentIndebtedness(borrowerId);
        BigDecimal projectedIndebtedness = currentIndebtedness.add(requestedAmount);
        return projectedIndebtedness.compareTo(RBI_INDEBTEDNESS_LIMIT) <= 0;
    }

    @Override
    public BigDecimal getCurrentIndebtedness(UUID borrowerId) {
        // Mocking current indebtedness for FR1.
        // In FR4/FR5, this would aggregate outstanding loans from the 'loans' table and external CIBIL loans.
        return new BigDecimal("50000.00"); // Assuming borrower already has 50K debt for demo
    }
}
