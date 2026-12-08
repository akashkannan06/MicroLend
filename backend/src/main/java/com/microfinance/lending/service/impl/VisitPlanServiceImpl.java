package com.microfinance.lending.service.impl;

import com.microfinance.lending.dto.VisitPlanRequest;
import com.microfinance.lending.dto.VisitPlanResponse;
import com.microfinance.lending.entity.Borrower;
import com.microfinance.lending.entity.JlgGroup;
import com.microfinance.lending.entity.User;
import com.microfinance.lending.entity.VisitPlan;
import com.microfinance.lending.enums.VisitPlanStatus;
import com.microfinance.lending.repository.BorrowerRepository;
import com.microfinance.lending.repository.JlgGroupRepository;
import com.microfinance.lending.repository.UserRepository;
import com.microfinance.lending.repository.VisitPlanRepository;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.VisitPlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class VisitPlanServiceImpl implements VisitPlanService {

    private final VisitPlanRepository visitPlanRepository;
    private final UserRepository userRepository;
    private final BorrowerRepository borrowerRepository;
    private final JlgGroupRepository jlgGroupRepository;
    private final AuditService auditService;

    public VisitPlanServiceImpl(VisitPlanRepository visitPlanRepository,
                                UserRepository userRepository,
                                BorrowerRepository borrowerRepository,
                                JlgGroupRepository jlgGroupRepository,
                                AuditService auditService) {
        this.visitPlanRepository = visitPlanRepository;
        this.userRepository = userRepository;
        this.borrowerRepository = borrowerRepository;
        this.jlgGroupRepository = jlgGroupRepository;
        this.auditService = auditService;
    }

    @Override
    @Transactional
    public VisitPlanResponse createVisitPlan(VisitPlanRequest request) {
        User officer = userRepository.findById(request.getOfficerId())
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        Borrower borrower = null;
        if (request.getBorrowerId() != null) {
            borrower = borrowerRepository.findById(request.getBorrowerId()).orElse(null);
        }

        JlgGroup group = null;
        if (request.getGroupId() != null) {
            group = jlgGroupRepository.findById(request.getGroupId()).orElse(null);
        }

        VisitPlan plan = new VisitPlan();
        plan.setOfficer(officer);
        plan.setBorrower(borrower);
        plan.setGroup(group);
        plan.setPlannedDate(request.getPlannedDate());
        plan.setPurpose(request.getPurpose());
        plan.setNotes(request.getNotes());
        plan.setStatus(VisitPlanStatus.SCHEDULED);

        plan = visitPlanRepository.save(plan);

        auditService.logAction("VisitPlan", plan.getPlanId().toString(), "VISIT_PLAN_CREATED", null, plan.getPurpose());

        return mapToResponse(plan);
    }

    @Override
    @Transactional
    public VisitPlanResponse updateVisitPlanStatus(UUID planId, String statusStr) {
        VisitPlan plan = visitPlanRepository.findById(planId)
                .orElseThrow(() -> new RuntimeException("Visit Plan not found"));

        VisitPlanStatus status = VisitPlanStatus.valueOf(statusStr.toUpperCase());
        plan.setStatus(status);

        plan = visitPlanRepository.save(plan);
        return mapToResponse(plan);
    }

    @Override
    public List<VisitPlanResponse> getOfficerVisitPlans(UUID officerId) {
        return visitPlanRepository.findByOfficer_Id(officerId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<VisitPlanResponse> getAllVisitPlans(User user) {
        if (user.getRole() == com.microfinance.lending.enums.Role.ADMIN) {
            return visitPlanRepository.findAll().stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        } else if (user.getRole() == com.microfinance.lending.enums.Role.BRANCH_MANAGER) {
            if (user.getBranch() == null) {
                return java.util.Collections.emptyList();
            }
            return visitPlanRepository.findByOfficer_Branch_Id(user.getBranch().getId()).stream()
                    .map(this::mapToResponse)
                    .collect(Collectors.toList());
        }
        return java.util.Collections.emptyList();
    }

    private VisitPlanResponse mapToResponse(VisitPlan plan) {
        VisitPlanResponse response = new VisitPlanResponse();
        response.setPlanId(plan.getPlanId());
        response.setOfficerId(plan.getOfficer().getId());
        if (plan.getBorrower() != null) response.setBorrowerId(plan.getBorrower().getId());
        if (plan.getGroup() != null) response.setGroupId(plan.getGroup().getGroupId());
        response.setPlannedDate(plan.getPlannedDate());
        response.setPurpose(plan.getPurpose());
        response.setStatus(plan.getStatus());
        response.setNotes(plan.getNotes());
        return response;
    }
}
