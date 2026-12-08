package com.microfinance.lending.service;

import com.microfinance.lending.dto.DisbursementRequest;
import com.microfinance.lending.dto.DisbursementResponse;
import org.springframework.core.io.Resource;

import java.util.UUID;

public interface DisbursementService {
    DisbursementResponse initiateDisbursement(DisbursementRequest request);
    DisbursementResponse approveCashDisbursement(UUID disbursementId, UUID approvedBy);
    DisbursementResponse reinitiateDisbursement(UUID failedDisbursementId, UUID initiatedBy);
    Resource generateBulkNeftBatch(UUID branchId, UUID generatedBy);
    DisbursementResponse processMockGatewayCallback(UUID disbursementId, String status, String bankResponse);
    java.util.List<DisbursementResponse> getPendingCashApprovals();
}
