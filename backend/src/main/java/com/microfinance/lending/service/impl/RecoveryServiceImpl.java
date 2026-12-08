package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.RecoveryActionPlanRequest;
import com.microfinance.lending.entity.Loan;
import com.microfinance.lending.entity.RecoveryActionPlan;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.enums.RecoveryActionPlanStatus;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.LoanRepository;
import com.microfinance.lending.repository.RecoveryActionPlanRepository;

import java.time.LocalDate;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.RecoveryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class RecoveryServiceImpl implements RecoveryService {

    private final RecoveryActionPlanRepository recoveryRepository;
    private final LoanRepository loanRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public RecoveryServiceImpl(RecoveryActionPlanRepository recoveryRepository,
                               LoanRepository loanRepository,
                               UserRepository userRepository,
                               AuditService auditService) {
        this.recoveryRepository = recoveryRepository;
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public RecoveryActionPlan createActionPlan(RecoveryActionPlanRequest request, String username) {
        User creator = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Creator not found"));
        Loan loan = loanRepository.findById(request.getLoanId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found"));
        User assignedOfficer = userRepository.findById(request.getAssignedOfficerId())
                .orElseThrow(() -> new ResourceNotFoundException("Officer not found"));

        if (request.getFollowUpDate() != null && request.getFollowUpDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Follow-up date cannot be in the past");
        }

        RecoveryActionPlan plan = new RecoveryActionPlan();
        plan.setLoan(loan);
        plan.setAssignedOfficer(assignedOfficer);
        plan.setActionPlanDate(request.getActionPlanDate());
        plan.setStrategy(request.getStrategy());
        plan.setFollowUpDate(request.getFollowUpDate());
        plan.setStatus(RecoveryActionPlanStatus.PENDING);
        plan.setRemarks(request.getRemarks());

        plan = recoveryRepository.save(plan);

        auditService.logAction("LOAN", loan.getLoanId().toString(), "CREATE_RECOVERY_PLAN", creator.getId(), null, "Created plan ID: " + plan.getPlanId());

        return plan;
    }

    @Override
    @Transactional
    public RecoveryActionPlan updateActionPlanStatus(UUID planId, String statusStr, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        RecoveryActionPlan plan = recoveryRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found"));

        RecoveryActionPlanStatus status = RecoveryActionPlanStatus.valueOf(statusStr.toUpperCase());
        plan.setStatus(status);
        plan = recoveryRepository.save(plan);

        auditService.logAction("LOAN", plan.getLoan().getLoanId().toString(), "UPDATE_RECOVERY_PLAN", user.getId(), null, "Status changed to " + status);

        return plan;
    }

    @Override
    public List<RecoveryActionPlan> getLoanRecoveryPlans(UUID loanId) {
        return recoveryRepository.findByLoan_LoanIdOrderByActionPlanDateDesc(loanId);
    }

    @Override
    public List<RecoveryActionPlan> getOfficerRecoveryPlans(UUID officerId) {
        return recoveryRepository.findByAssignedOfficer_Id(officerId);
    }
}
