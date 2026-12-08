package com.microfinance.lending.service;

import com.microfinance.lending.dto.RecoveryActionPlanRequest;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.RecoveryActionPlan;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.RecoveryActionPlanStatus;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.RecoveryActionPlanRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.impl.RecoveryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RecoveryServiceTest {

    @Mock
    private RecoveryActionPlanRepository recoveryRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private RecoveryServiceImpl recoveryService;

    private UUID loanId;
    private UUID officerId;
    private Loan loan;
    private User officer;

    @BeforeEach
    void setUp() {
        loanId = UUID.randomUUID();
        officerId = UUID.randomUUID();

        loan = new Loan();
        loan.setLoanId(loanId);
        loan.setLoanNumber("L-9999");

        officer = new User();
        officer.setId(officerId);
        officer.setUsername("officer1");
    }

    @Test
    void testCreateActionPlan() {
        RecoveryActionPlanRequest request = new RecoveryActionPlanRequest();
        request.setLoanId(loanId);
        request.setAssignedOfficerId(officerId);
        request.setStrategy("Visit home and negotiate");
        request.setFollowUpDate(LocalDate.now().plusDays(3));

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(userRepository.findById(officerId)).thenReturn(Optional.of(officer));
        when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(officer));
        when(recoveryRepository.save(any(RecoveryActionPlan.class))).thenAnswer(i -> i.getArgument(0));

        RecoveryActionPlan plan = recoveryService.createActionPlan(request, "manager1");

        assertEquals(RecoveryActionPlanStatus.PENDING, plan.getStatus());
        assertEquals("Visit home and negotiate", plan.getStrategy());
        assertEquals(LocalDate.now().plusDays(3), plan.getFollowUpDate());
        assertEquals(loan, plan.getLoan());
        assertEquals(officer, plan.getAssignedOfficer());
        verify(auditService, times(1)).logAction(anyString(), anyString(), anyString(), any(), any(), anyString());
    }

    @Test
    void testCreateActionPlanInvalidFollowUpDate() {
        RecoveryActionPlanRequest request = new RecoveryActionPlanRequest();
        request.setLoanId(loanId);
        request.setAssignedOfficerId(officerId);
        request.setFollowUpDate(LocalDate.now().minusDays(1)); // Past date

        when(loanRepository.findById(loanId)).thenReturn(Optional.of(loan));
        when(userRepository.findById(officerId)).thenReturn(Optional.of(officer));
        when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(officer));



        assertThrows(IllegalArgumentException.class, () -> {
            recoveryService.createActionPlan(request, "manager1");
        });
    }

    @Test
    void testUpdateStatusToEscalated() {
        UUID planId = UUID.randomUUID();
        RecoveryActionPlan plan = new RecoveryActionPlan();
        plan.setPlanId(planId);
        plan.setStatus(RecoveryActionPlanStatus.PENDING);
        plan.setLoan(loan);

        when(recoveryRepository.findById(planId)).thenReturn(Optional.of(plan));
        when(userRepository.findByUsername("officer1")).thenReturn(Optional.of(officer));
        when(recoveryRepository.save(any(RecoveryActionPlan.class))).thenAnswer(i -> i.getArgument(0));

        RecoveryActionPlan updated = recoveryService.updateActionPlanStatus(planId, "ESCALATED_TO_LEGAL", "officer1");

        assertEquals(RecoveryActionPlanStatus.ESCALATED_TO_LEGAL, updated.getStatus());
        verify(auditService, times(1)).logAction(anyString(), anyString(), anyString(), any(), any(), anyString());
    }
}
