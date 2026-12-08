package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.OperatingExpenseRequest;
import com.microfinance.lending.dto.OperatingExpenseResponse;
import com.microfinance.lending.entity.Branch;
import com.microfinance.lending.entity.OperatingExpense;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.repository.BranchRepository;
import com.microfinance.lending.repository.OperatingExpenseRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.OperatingExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import com.microfinance.lending.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.context.ApplicationEventPublisher;
import com.microfinance.lending.event.OperatingExpenseCreatedEvent;

@Service

public class OperatingExpenseServiceImpl implements OperatingExpenseService {

    private final OperatingExpenseRepository operatingExpenseRepository;
    private final BranchRepository branchRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    public OperatingExpenseServiceImpl(OperatingExpenseRepository operatingExpenseRepository, BranchRepository branchRepository, AuditService auditService, ApplicationEventPublisher eventPublisher) {
        this.operatingExpenseRepository = operatingExpenseRepository;
        this.branchRepository = branchRepository;
        this.auditService = auditService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public OperatingExpenseResponse recordExpense(UUID branchId, OperatingExpenseRequest request) {
        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() -> new RuntimeException("Branch not found"));

        User currentUser = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        OperatingExpense expense = new OperatingExpense();
        expense.setBranch(branch);
        expense.setExpenseDate(request.getExpenseDate());
        expense.setCategory(request.getCategory());
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setRecordedBy(currentUser);

        expense = operatingExpenseRepository.save(expense);

        auditService.logAction(
                "operating_expenses",
                expense.getExpenseId().toString(),
                "EXPENSE_RECORDED",
                currentUser.getId(),
                null,
                "Recorded operating expense of amount " + expense.getAmount() + " for branch " + branchId
        );

        eventPublisher.publishEvent(new OperatingExpenseCreatedEvent(this, expense));

        return mapToResponse(expense);
    }

    @Override
    public List<OperatingExpenseResponse> getBranchExpenses(UUID branchId) {
        branchRepository.findById(branchId)
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        return operatingExpenseRepository.findByBranch_IdOrderByExpenseDateDesc(branchId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private OperatingExpenseResponse mapToResponse(OperatingExpense expense) {
        OperatingExpenseResponse response = new OperatingExpenseResponse();
        response.setExpenseId(expense.getExpenseId());
        response.setBranchId(expense.getBranch().getId());
        response.setExpenseDate(expense.getExpenseDate());
        response.setCategory(expense.getCategory());
        response.setAmount(expense.getAmount());
        response.setDescription(expense.getDescription());
        response.setRecordedBy(expense.getRecordedBy().getId());
        response.setCreatedAt(expense.getCreatedAt());
        return response;
    }
}



