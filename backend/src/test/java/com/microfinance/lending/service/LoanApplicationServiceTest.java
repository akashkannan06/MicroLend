package com.microfinance.lending.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microfinance.lending.dto.CreateApplicationRequest;
import com.microfinance.lending.dto.ReviewApplicationRequest;
import com.microfinance.lending.entity.*;
import com.microfinance.lending.enums.ApplicationStatus;
import com.microfinance.lending.enums.KycStatus;
import com.microfinance.lending.enums.Role;
import com.microfinance.lending.exception.InvalidProductConfigurationException;
import com.microfinance.lending.repository.*;
import com.microfinance.lending.service.impl.LoanApplicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LoanApplicationServiceTest {

    private LoanApplicationRepository loanApplicationRepository;
    private BorrowerRepository borrowerRepository;
    private JlgGroupRepository jlgGroupRepository;
    private JlgMemberRepository jlgMemberRepository;
    private LoanProductRepository loanProductRepository;
    private BranchRepository branchRepository;
    private UserRepository userRepository;
    private AuditService auditService;
    private ObjectMapper objectMapper;

    private LoanApplicationService loanApplicationService;

    @BeforeEach
    void setUp() {
        loanApplicationRepository = mock(LoanApplicationRepository.class);
        borrowerRepository = mock(BorrowerRepository.class);
        jlgGroupRepository = mock(JlgGroupRepository.class);
        jlgMemberRepository = mock(JlgMemberRepository.class);
        loanProductRepository = mock(LoanProductRepository.class);
        branchRepository = mock(BranchRepository.class);
        userRepository = mock(UserRepository.class);
        auditService = mock(AuditService.class);
        objectMapper = new ObjectMapper();

        loanApplicationService = new LoanApplicationServiceImpl(
                loanApplicationRepository, borrowerRepository, jlgGroupRepository,
                jlgMemberRepository, loanProductRepository, branchRepository,
                userRepository, auditService, objectMapper
        );
    }

    @Test
    void createApplication_borrowerNotVerified_throwsException() {
        CreateApplicationRequest request = new CreateApplicationRequest();
        request.setBorrowerId(UUID.randomUUID());

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");

        Borrower borrower = new Borrower();
        borrower.setKycStatus(KycStatus.PENDING);

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(borrowerRepository.findById(request.getBorrowerId())).thenReturn(Optional.of(borrower));

        assertThrows(InvalidProductConfigurationException.class, () -> loanApplicationService.createApplication(request, "testuser"));
    }

    @Test
    void createApplication_invalidAmount_throwsException() {
        CreateApplicationRequest request = new CreateApplicationRequest();
        request.setBorrowerId(UUID.randomUUID());
        request.setProductId(UUID.randomUUID());
        request.setAppliedAmount(new BigDecimal("1000.00"));

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("testuser");

        Borrower borrower = new Borrower();
        borrower.setKycStatus(KycStatus.VERIFIED);

        LoanProduct product = new LoanProduct();
        product.setIsActive(true);
        product.setMinAmount(new BigDecimal("5000.00"));
        product.setMaxAmount(new BigDecimal("10000.00"));

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(borrowerRepository.findById(request.getBorrowerId())).thenReturn(Optional.of(borrower));
        when(loanProductRepository.findById(request.getProductId())).thenReturn(Optional.of(product));

        assertThrows(InvalidProductConfigurationException.class, () -> loanApplicationService.createApplication(request, "testuser"));
    }

    @Test
    void reviewApplication_makerCheckerViolation_throwsException() {
        UUID appId = UUID.randomUUID();
        ReviewApplicationRequest request = new ReviewApplicationRequest();
        request.setDecision(ReviewApplicationRequest.Decision.APPROVE);
        request.setRemarks("Approved");

        User loanOfficer = new User();
        loanOfficer.setId(UUID.randomUUID());
        loanOfficer.setUsername("loanofficer");

        LoanApplication application = new LoanApplication();
        application.setApplicationId(appId);
        application.setStatus(ApplicationStatus.UNDER_REVIEW);
        application.setRecommendedAmount(new BigDecimal("20000.00")); // Above maker-checker limit
        application.setLoanOfficer(loanOfficer);

        when(userRepository.findByUsername("loanofficer")).thenReturn(Optional.of(loanOfficer));
        when(loanApplicationRepository.findById(appId)).thenReturn(Optional.of(application));

        assertThrows(AccessDeniedException.class, () -> loanApplicationService.reviewApplication(appId, request, "loanofficer"));
    }

    @Test
    void reviewApplication_escalationViolation_throwsException() {
        UUID appId = UUID.randomUUID();
        ReviewApplicationRequest request = new ReviewApplicationRequest();
        request.setDecision(ReviewApplicationRequest.Decision.APPROVE);
        request.setRemarks("Approved");

        User manager = new User();
        manager.setId(UUID.randomUUID());
        manager.setUsername("branchmanager");
        manager.setRole(Role.BRANCH_MANAGER);

        User officer = new User();
        officer.setId(UUID.randomUUID());

        LoanApplication application = new LoanApplication();
        application.setApplicationId(appId);
        application.setStatus(ApplicationStatus.UNDER_REVIEW);
        application.setRecommendedAmount(new BigDecimal("60000.00")); // Above 50,000 threshold
        application.setLoanOfficer(officer);

        when(userRepository.findByUsername("branchmanager")).thenReturn(Optional.of(manager));
        when(loanApplicationRepository.findById(appId)).thenReturn(Optional.of(application));

        assertThrows(AccessDeniedException.class, () -> loanApplicationService.reviewApplication(appId, request, "branchmanager"));
    }
}
