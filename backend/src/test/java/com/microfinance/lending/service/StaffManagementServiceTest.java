package com.microfinance.lending.service;

import com.microfinance.lending.dto.PortfolioTransferRequest;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.StaffManagementServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StaffManagementServiceTest {

    private StaffManagementServiceImpl staffManagementService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        BranchRepository branchRepo = Mockito.mock(BranchRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        LoanOfficerProfileRepository profileRepo = Mockito.mock(LoanOfficerProfileRepository.class);
        LoanOfficerTargetRepository targetRepo = Mockito.mock(LoanOfficerTargetRepository.class);
        LoanApplicationRepository loanRepo = Mockito.mock(LoanApplicationRepository.class);
        JlgGroupRepository jlgRepo = Mockito.mock(JlgGroupRepository.class);
        VisitPlanRepository visitRepo = Mockito.mock(VisitPlanRepository.class);
        FieldVisitRepository fieldVisitRepo = Mockito.mock(FieldVisitRepository.class);
        TrainingAttendanceRepository attendanceRepo = Mockito.mock(TrainingAttendanceRepository.class);
        AuditService auditService = Mockito.mock(AuditService.class);
        
        staffManagementService = new StaffManagementServiceImpl(
            branchRepo, userRepository, profileRepo, targetRepo, loanRepo, 
            jlgRepo, visitRepo, fieldVisitRepo, attendanceRepo, auditService
        );
    }

    @Test
    void testTransferPortfolio_SameOfficer_ThrowsException() {
        PortfolioTransferRequest request = new PortfolioTransferRequest();
        UUID id = UUID.randomUUID();
        request.setOldOfficerId(id);
        request.setNewOfficerId(id);
        
        assertThrows(IllegalArgumentException.class, () -> staffManagementService.transferPortfolio(request));
    }

    @Test
    void testTransferPortfolio_NewOfficerInactive_ThrowsException() {
        PortfolioTransferRequest request = new PortfolioTransferRequest();
        UUID oldId = UUID.randomUUID();
        UUID newId = UUID.randomUUID();
        request.setOldOfficerId(oldId);
        request.setNewOfficerId(newId);
        
        User oldUser = new User(); oldUser.setId(oldId);
        User newUser = new User(); newUser.setId(newId); newUser.setRole(Role.LOAN_OFFICER); newUser.setActive(false);
        
        Mockito.when(userRepository.findById(oldId)).thenReturn(Optional.of(oldUser));
        Mockito.when(userRepository.findById(newId)).thenReturn(Optional.of(newUser));
        
        assertThrows(IllegalArgumentException.class, () -> staffManagementService.transferPortfolio(request));
    }
}
