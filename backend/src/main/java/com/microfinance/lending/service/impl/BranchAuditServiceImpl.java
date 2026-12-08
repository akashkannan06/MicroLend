package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.AuditChecklistItemRequest;
import com.microfinance.lending.dto.AuditChecklistItemResponse;
import com.microfinance.lending.dto.BranchAuditRequest;
import com.microfinance.lending.dto.BranchAuditResponse;
import com.microfinance.lending.entity.AuditChecklistItem;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.BranchAudit;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.repository.BranchAuditRepository;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.BranchAuditService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BranchAuditServiceImpl implements BranchAuditService {

    private final BranchAuditRepository branchAuditRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public BranchAuditServiceImpl(BranchAuditRepository branchAuditRepository,
                                  BranchRepository branchRepository,
                                  UserRepository userRepository,
                                  AuditService auditService) {
        this.branchAuditRepository = branchAuditRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public BranchAuditResponse createAudit(UUID branchId, UUID auditorId, BranchAuditRequest request) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new RuntimeException("Branch not found"));
                
        User auditor = userRepository.findById(auditorId)
                .orElseThrow(() -> new RuntimeException("Auditor not found"));

        BranchAudit audit = new BranchAudit();
        audit.setBranch(branch);
        audit.setAuditor(auditor);
        audit.setAuditDate(LocalDate.now());
        audit.setRemarks(request.getRemarks());

        if (request.getChecklistItems() != null && !request.getChecklistItems().isEmpty()) {
            int passedCount = 0;
            for (AuditChecklistItemRequest itemReq : request.getChecklistItems()) {
                AuditChecklistItem item = new AuditChecklistItem();
                item.setCheckName(itemReq.getCheckName());
                item.setIsPassed(itemReq.getIsPassed());
                item.setRemarks(itemReq.getRemarks());
                audit.addChecklistItem(item);
                
                if (Boolean.TRUE.equals(itemReq.getIsPassed())) {
                    passedCount++;
                }
            }
            
            BigDecimal score = BigDecimal.valueOf((double) passedCount / request.getChecklistItems().size() * 100.0)
                    .setScale(2, RoundingMode.HALF_UP);
            audit.setComplianceScore(score);
        } else {
            audit.setComplianceScore(BigDecimal.ZERO);
        }

        audit = branchAuditRepository.save(audit);

        auditService.logAction("BranchAudit", audit.getAuditId().toString(), "BRANCH_AUDITED", auditorId, null, audit.getComplianceScore().toString());

        return mapToResponse(audit);
    }

    @Override
    public List<BranchAuditResponse> getBranchAudits(UUID branchId) {
        return branchAuditRepository.findByBranch_Id(branchId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BranchAuditResponse mapToResponse(BranchAudit audit) {
        BranchAuditResponse response = new BranchAuditResponse();
        response.setAuditId(audit.getAuditId());
        response.setBranchId(audit.getBranch().getId());
        response.setAuditorId(audit.getAuditor().getId());
        response.setAuditDate(audit.getAuditDate());
        response.setComplianceScore(audit.getComplianceScore());
        response.setRemarks(audit.getRemarks());
        
        response.setChecklistItems(audit.getChecklistItems().stream().map(item -> {
            AuditChecklistItemResponse itemResp = new AuditChecklistItemResponse();
            itemResp.setItemId(item.getItemId());
            itemResp.setCheckName(item.getCheckName());
            itemResp.setIsPassed(item.getIsPassed());
            itemResp.setRemarks(item.getRemarks());
            return itemResp;
        }).collect(Collectors.toList()));
        
        return response;
    }
}
