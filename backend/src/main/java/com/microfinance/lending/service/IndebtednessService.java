package com.microfinance.lending.service;

import java.math.BigDecimal;
import java.util.UUID;

public interface IndebtednessService {
    boolean isEligibleForLoan(UUID borrowerId, BigDecimal requestedAmount);
    BigDecimal getCurrentIndebtedness(UUID borrowerId);
}
