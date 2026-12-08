package com.microfinance.lending.service;

import com.microfinance.lending.dto.BranchAuditRequest;
import com.microfinance.lending.dto.BranchAuditResponse;

import java.util.List;
import java.util.UUID;

public interface BranchAuditService {
    BranchAuditResponse createAudit(UUID branchId, UUID auditorId, BranchAuditRequest request);
    List<BranchAuditResponse> getBranchAudits(UUID branchId);
}
