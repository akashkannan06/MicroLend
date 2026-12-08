package com.microfinance.lending.service;

import com.microfinance.lending.dto.BranchAuditRequest;
import com.microfinance.lending.repository.BranchAuditRepository;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.impl.BranchAuditServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class BranchAuditServiceTest {

    private BranchAuditServiceImpl branchAuditService;
    private BranchRepository branchRepository;

    @BeforeEach
    void setUp() {
        BranchAuditRepository auditRepo = Mockito.mock(BranchAuditRepository.class);
        branchRepository = Mockito.mock(BranchRepository.class);
        UserRepository userRepo = Mockito.mock(UserRepository.class);
        AuditService auditService = Mockito.mock(AuditService.class);
        
        branchAuditService = new BranchAuditServiceImpl(auditRepo, branchRepository, userRepo, auditService);
    }

    @Test
    void testCreateAudit_BranchNotFound_ThrowsException() {
        BranchAuditRequest request = new BranchAuditRequest();
        UUID branchId = UUID.randomUUID();
        UUID auditorId = UUID.randomUUID();
        
        Mockito.when(branchRepository.findById(branchId)).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> branchAuditService.createAudit(branchId, auditorId, request));
    }
}
