package com.microfinance.lending.service;

import com.microfinance.lending.dto.OperatingExpenseRequest;
import com.microfinance.lending.dto.OperatingExpenseResponse;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.OperatingExpense;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.ExpenseCategory;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.OperatingExpenseRepository;
import com.microfinance.lending.service.impl.OperatingExpenseServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperatingExpenseServiceTest {

    @Mock
    private OperatingExpenseRepository operatingExpenseRepository;
    @Mock
    private BranchRepository branchRepository;
    @Mock
    private AuditService auditService;
    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private OperatingExpenseServiceImpl operatingExpenseService;

    private User user;
    private Branch branch;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(UUID.randomUUID());
        user.setRole(Role.ADMIN);
        branch = new Branch();
        branch.setId(UUID.randomUUID());

        org.springframework.security.core.context.SecurityContext context = org.springframework.security.core.context.SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
        org.springframework.security.core.context.SecurityContextHolder.setContext(context);
    }

    @Test
    void testRecordExpense() {
        
        
        when(branchRepository.findById(branch.getId())).thenReturn(Optional.of(branch));

        OperatingExpenseRequest req = new OperatingExpenseRequest();
        req.setExpenseDate(LocalDate.now());
        req.setCategory(ExpenseCategory.RENT);
        req.setAmount(new BigDecimal("1500"));
        req.setDescription("Monthly Rent");

        OperatingExpense savedExpense = new OperatingExpense();
        savedExpense.setExpenseId(UUID.randomUUID());
        savedExpense.setBranch(branch);
        savedExpense.setExpenseDate(req.getExpenseDate());
        savedExpense.setCategory(req.getCategory());
        savedExpense.setAmount(req.getAmount());
        savedExpense.setDescription(req.getDescription());
        savedExpense.setRecordedBy(user);
        savedExpense.setCreatedAt(LocalDateTime.now());

        when(operatingExpenseRepository.save(any(OperatingExpense.class))).thenReturn(savedExpense);

        OperatingExpenseResponse res = operatingExpenseService.recordExpense(branch.getId(), req);

        assertNotNull(res);
        assertEquals(req.getAmount(), res.getAmount());
        assertEquals(ExpenseCategory.RENT, res.getCategory());
        verify(auditService, times(1)).logAction(any(), any(), eq("EXPENSE_RECORDED"), any(), any(), any());
    }
}


