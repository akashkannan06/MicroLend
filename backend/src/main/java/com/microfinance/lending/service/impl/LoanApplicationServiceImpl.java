package com.microfinance.lending.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.*;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ApplicationStatus;
import com.microfinance.lending.enums.KycStatus;
import com.microfinance.lending.enums.MembershipStatus;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.exception.InvalidProductConfigurationException;
import com.microfinance.lending.exception.ResourceNotFoundException;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.AuditService;
import com.microfinance.lending.service.LoanApplicationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class LoanApplicationServiceImpl implements LoanApplicationService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final BorrowerRepository borrowerRepository;
    private final JlgGroupRepository jlgGroupRepository;
    private final JlgMemberRepository jlgMemberRepository;
    private final LoanProductRepository loanProductRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;

    public LoanApplicationServiceImpl(LoanApplicationRepository loanApplicationRepository,
                                      BorrowerRepository borrowerRepository,
                                      JlgGroupRepository jlgGroupRepository,
                                      JlgMemberRepository jlgMemberRepository,
                                      LoanProductRepository loanProductRepository,
                                      BranchRepository branchRepository,
                                      UserRepository userRepository,
                                      AuditService auditService,
                                      ObjectMapper objectMapper) {
        this.loanApplicationRepository = loanApplicationRepository;
        this.borrowerRepository = borrowerRepository;
        this.jlgGroupRepository = jlgGroupRepository;
        this.jlgMemberRepository = jlgMemberRepository;
        this.loanProductRepository = loanProductRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public LoanApplicationResponse createApplication(CreateApplicationRequest request, String username) {
        User loanOfficer = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Borrower borrower = borrowerRepository.findById(request.getBorrowerId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrower not found"));

        if (borrower.getKycStatus() != KycStatus.VERIFIED) {
            throw new InvalidProductConfigurationException("Borrower KYC must be VERIFIED before applying for a loan");
        }

        LoanProduct product = loanProductRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Loan Product not found"));

        if (!product.getIsActive()) {
            throw new InvalidProductConfigurationException("Loan Product is not active");
        }

        if (product.getMinCibilScore() != null && (borrower.getCibilScore() == null || borrower.getCibilScore() < product.getMinCibilScore())) {
            throw new InvalidProductConfigurationException("Borrower credit score does not meet product minimum requirement");
        }

        if (request.getAppliedAmount().compareTo(product.getMinAmount()) < 0 || request.getAppliedAmount().compareTo(product.getMaxAmount()) > 0) {
            throw new InvalidProductConfigurationException("Applied amount exceeds product limits");
        }

        if (product.getTenureMonthsOptions() != null && !product.getTenureMonthsOptions().contains(request.getTenureMonths())) {
            throw new InvalidProductConfigurationException("Invalid tenure selected for this product");
        }

        JlgGroup group = null;
        if (request.getGroupId() != null) {
            group = jlgGroupRepository.findById(request.getGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("JLG not found"));

            boolean isMember = jlgMemberRepository.existsByBorrower_IdAndStatus(borrower.getId(), MembershipStatus.ACTIVE);
            if (!isMember) {
                throw new InvalidProductConfigurationException("Borrower is not an active member of the specified group");
            }
        }

        Branch branch = branchRepository.findById(request.getBranchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found"));

        LoanApplication application = new LoanApplication();
        application.setApplicationNumber("APP-" + System.currentTimeMillis());
        application.setBorrower(borrower);
        application.setGroup(group);
        application.setProduct(product);
        application.setLoanOfficer(loanOfficer);
        application.setBranch(branch);
        application.setAppliedAmount(request.getAppliedAmount());
        application.setTenureMonths(request.getTenureMonths());
        application.setPurpose(request.getPurpose());
        application.setDocumentLanguage(request.getDocumentLanguage());
        application.setStatus(ApplicationStatus.DRAFT);

        LoanApplication saved = loanApplicationRepository.save(application);

        auditService.logAction("loan_applications", saved.getApplicationId().toString(), "CREATE_APPLICATION", loanOfficer.getId(), null, mapToJson(saved));

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LoanApplicationResponse getApplication(UUID applicationId) {
        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));
        return mapToResponse(application);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LoanApplicationResponse> searchApplications(UUID branchId, UUID borrowerId, ApplicationStatus status, Pageable pageable) {
        return loanApplicationRepository.searchApplications(branchId, borrowerId, status, pageable).map(this::mapToResponse);
    }

    @Override
    @Transactional
    public void submitApplication(UUID applicationId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (application.getStatus() != ApplicationStatus.DRAFT) {
            throw new InvalidProductConfigurationException("Only DRAFT applications can be submitted");
        }

        application.setStatus(ApplicationStatus.SUBMITTED);
        application.setChecklistVerified(true);
        loanApplicationRepository.save(application);

        auditService.logAction("loan_applications", application.getApplicationId().toString(), "SUBMIT_APPLICATION", user.getId(), "{\"status\":\"DRAFT\"}", "{\"status\":\"SUBMITTED\"}");
    }

    @Override
    @Transactional
    public void addRecommendation(UUID applicationId, OfficerRecommendationRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new InvalidProductConfigurationException("Only SUBMITTED applications can be recommended");
        }

        if (!application.getLoanOfficer().getId().equals(user.getId())) {
            throw new AccessDeniedException("Only the assigned loan officer can add a recommendation");
        }

        application.setSiteVisitDate(request.getSiteVisitDate());
        application.setSiteVisitNotes(request.getSiteVisitNotes());
        application.setRecommendedAmount(request.getRecommendedAmount());
        application.setLoanOfficerRecommendation(request.getRecommendation());
        application.setStatus(ApplicationStatus.UNDER_REVIEW);

        loanApplicationRepository.save(application);

        auditService.logAction("loan_applications", application.getApplicationId().toString(), "RECOMMEND_APPLICATION", user.getId(), "{\"status\":\"SUBMITTED\"}", "{\"status\":\"UNDER_REVIEW\"}");
    }

    @Override
    @Transactional
    public void reviewApplication(UUID applicationId, ReviewApplicationRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (application.getStatus() != ApplicationStatus.UNDER_REVIEW) {
            throw new InvalidProductConfigurationException("Only applications UNDER_REVIEW can be reviewed");
        }

        if (request.getDecision() == ReviewApplicationRequest.Decision.APPROVE && application.getRecommendedAmount().compareTo(new BigDecimal("10000.00")) > 0) {
            if (application.getLoanOfficer().getId().equals(user.getId())) {
                throw new AccessDeniedException("Maker-checker rule violation: The loan officer who recommended the application cannot approve it.");
            }
        }

        if (request.getDecision() == ReviewApplicationRequest.Decision.APPROVE && application.getRecommendedAmount().compareTo(new BigDecimal("50000.00")) > 0) {
            if (user.getRole() != Role.CREDIT_COMMITTEE && user.getRole() != Role.ADMIN) {
                throw new AccessDeniedException("Loans above 50,000 must be approved by the CREDIT_COMMITTEE");
            }
        }

        String oldStatus = application.getStatus().name();

        if (request.getDecision() == ReviewApplicationRequest.Decision.APPROVE) {
            application.setStatus(ApplicationStatus.APPROVED);
            application.setApprovedAt(LocalDateTime.now());
            if (user.getRole() == Role.CREDIT_COMMITTEE) {
                application.setCreditCommitteeRemarks(request.getRemarks());
            } else {
                application.setBranchManagerRemarks(request.getRemarks());
            }
        } else if (request.getDecision() == ReviewApplicationRequest.Decision.REJECT) {
            application.setStatus(ApplicationStatus.REJECTED);
            application.setRejectedAt(LocalDateTime.now());
            application.setRejectionReason(request.getRejectionReasonCode());
            application.setRejectionRemarks(request.getRemarks());
        } else if (request.getDecision() == ReviewApplicationRequest.Decision.SEND_BACK) {
            application.setStatus(ApplicationStatus.DRAFT);
            application.setBranchManagerRemarks(request.getRemarks());
        }

        loanApplicationRepository.save(application);

        auditService.logAction("loan_applications", application.getApplicationId().toString(), "REVIEW_APPLICATION", user.getId(), "{\"status\":\"" + oldStatus + "\"}", "{\"status\":\"" + application.getStatus().name() + "\"}");
    }

    @Override
    @Transactional
    public void simulateESign(UUID applicationId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        LoanApplication application = loanApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan application not found"));

        if (application.getStatus() != ApplicationStatus.APPROVED) {
            throw new InvalidProductConfigurationException("Only APPROVED applications can be e-signed");
        }

        auditService.logAction("loan_applications", application.getApplicationId().toString(), "MOCK_ESIGN_AGREEMENT", user.getId(), null, "{\"eSignStatus\":\"COMPLETED\"}");
    }

    private LoanApplicationResponse mapToResponse(LoanApplication application) {
        LoanApplicationResponse response = new LoanApplicationResponse();
        response.setApplicationId(application.getApplicationId());
        response.setApplicationNumber(application.getApplicationNumber());
        response.setBorrowerId(application.getBorrower().getId());
        response.setBorrowerName(application.getBorrower().getFullName());
        if (application.getGroup() != null) {
            response.setGroupId(application.getGroup().getGroupId());
        }
        response.setProductId(application.getProduct().getProductId());
        response.setProductName(application.getProduct().getProductName());
        response.setLoanOfficerId(application.getLoanOfficer().getId());
        response.setLoanOfficerName(application.getLoanOfficer().getUsername());
        response.setBranchId(application.getBranch().getId());
        response.setAppliedAmount(application.getAppliedAmount());
        response.setRecommendedAmount(application.getRecommendedAmount());
        response.setTenureMonths(application.getTenureMonths());
        response.setPurpose(application.getPurpose());
        response.setStatus(application.getStatus());
        response.setChecklistVerified(application.getChecklistVerified());
        response.setSiteVisitDate(application.getSiteVisitDate());
        response.setSiteVisitNotes(application.getSiteVisitNotes());
        response.setLoanOfficerRecommendation(application.getLoanOfficerRecommendation());
        response.setBranchManagerRemarks(application.getBranchManagerRemarks());
        response.setCreditCommitteeRemarks(application.getCreditCommitteeRemarks());
        response.setRejectionReason(application.getRejectionReason());
        response.setRejectionRemarks(application.getRejectionRemarks());
        response.setCreatedAt(application.getCreatedAt());
        response.setApprovedAt(application.getApprovedAt());
        response.setRejectedAt(application.getRejectedAt());
        response.setDocumentLanguage(application.getDocumentLanguage());
        return response;
    }

    private String mapToJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return "{}";
        }
    }
}
