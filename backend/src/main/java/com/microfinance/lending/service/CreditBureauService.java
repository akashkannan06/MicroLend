package com.microfinance.lending.service;

import com.microfinance.lending.dto.CreditAssessmentResponse;

import java.util.UUID;

public interface CreditBureauService {
    CreditAssessmentResponse runCreditAssessment(UUID borrowerId);
}
