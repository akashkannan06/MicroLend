package com.microfinance.lending.service;

import com.microfinance.lending.dto.OperatingExpenseRequest;
import com.microfinance.lending.dto.OperatingExpenseResponse;

import java.util.List;
import java.util.UUID;

public interface OperatingExpenseService {
    OperatingExpenseResponse recordExpense(UUID branchId, OperatingExpenseRequest request);
    List<OperatingExpenseResponse> getBranchExpenses(UUID branchId);
}
