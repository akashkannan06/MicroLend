package com.microfinance.lending.service;

import com.microfinance.lending.dto.DelinquencyResponse;
import com.microfinance.lending.dto.ParMetricsResponse;
import com.microfinance.lending.dto.TrendReportResponse;
import com.microfinance.lending.entity.Loan;

import java.time.LocalDate;
import java.util.UUID;

public interface DelinquencyService {

    DelinquencyResponse calculateDpdForLoan(UUID loanId);
    
    void runDailyDelinquencyJob();
    
    ParMetricsResponse calculateParMetrics(UUID branchId);

    TrendReportResponse getDelinquencyTrendReport(UUID branchId, UUID productId, UUID officerId, LocalDate startDate, LocalDate endDate);
}
