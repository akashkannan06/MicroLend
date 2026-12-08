package com.microfinance.lending.service;

import com.microfinance.lending.dto.VisitPlanRequest;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.repository.JlgGroupRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.repository.VisitPlanRepository;
import com.microfinance.lending.service.impl.VisitPlanServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class VisitPlanServiceTest {

    private VisitPlanServiceImpl visitPlanService;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        VisitPlanRepository planRepo = Mockito.mock(VisitPlanRepository.class);
        userRepository = Mockito.mock(UserRepository.class);
        BorrowerRepository borrowerRepo = Mockito.mock(BorrowerRepository.class);
        JlgGroupRepository groupRepo = Mockito.mock(JlgGroupRepository.class);
        AuditService auditService = Mockito.mock(AuditService.class);
        
        visitPlanService = new VisitPlanServiceImpl(planRepo, userRepository, borrowerRepo, groupRepo, auditService);
    }

    @Test
    void testCreateVisitPlan_OfficerNotFound_ThrowsException() {
        VisitPlanRequest request = new VisitPlanRequest();
        request.setOfficerId(UUID.randomUUID());
        request.setPlannedDate(LocalDate.now());
        request.setPurpose("Routine check");
        
        Mockito.when(userRepository.findById(Mockito.any(UUID.class))).thenReturn(Optional.empty());
        
        assertThrows(RuntimeException.class, () -> visitPlanService.createVisitPlan(request));
    }
}
